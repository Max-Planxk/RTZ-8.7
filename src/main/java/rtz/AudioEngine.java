package rtz;

import javax.sound.sampled.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class AudioEngine implements AutoCloseable {
    private static final int RATE = 44100;
    private static final int BLOCK = 512;

    private record Note(Voice voice, double pan) {}

    private final ArrayBlockingQueue<Note> queue =
            new ArrayBlockingQueue<>(32);

    private final AtomicInteger dropped = new AtomicInteger();
    private final StudioRenderer mixer = new StudioRenderer(BLOCK);
    private final PcmTap tap = new PcmTap(4096);
    private final SourceDataLine line;
    private final Thread audioThread;

    private volatile boolean running = true;
    private volatile RuntimeException failure;

    public AudioEngine() throws LineUnavailableException {
        AudioFormat format =
            new AudioFormat(RATE, 16, 2, true, false);

        line = AudioSystem.getSourceDataLine(format);
        line.open(format, BLOCK * 4 * 4);

        audioThread = new Thread(this::audioLoop, "rtz-audio");
        audioThread.start();
    }

    public boolean trigger(int midiNote, double pan) {
        InstrumentSettings defaults = InstrumentSettings.defaults();

        return trigger(midiNote, new InstrumentSettings(
                defaults.waveform(), pan,
                defaults.holdSeconds(), defaults.envelope()));
    }

    public boolean trigger(int midiNote, InstrumentSettings settings) {
        if (!running) return false;

        Voice voice = settings.createVoice(midiNote, RATE);
        return queue.offer(new Note(voice, settings.pan()));
    }

    private void audioLoop() {
        byte[] pcm = new byte[BLOCK * 4];

        try {
            line.start();

            while (running) {
                Note note;

                for (int i = 0;
                     i < 32 && (note = queue.poll()) != null; i++) {
                    if (!mixer.add(note.voice(), note.pan())) {
                        dropped.incrementAndGet();
                    }
                }

                dropped.addAndGet(mixer.render(pcm, BLOCK));
                tap.accept(pcm, BLOCK);

                int written = line.write(pcm, 0, pcm.length);

                if (running && written != pcm.length) {
                    throw new IllegalStateException(
                            "Incomplete audio write");
                }
            }

            line.drain();
        } catch (RuntimeException ex) {
            if (running) failure = ex;
        } finally {
            running = false;
            line.close();
        }
    }

    public void startLoop(double bpm, StepPattern pattern) {
        if (!running) throw new IllegalStateException("Audio engine is stopped");
        mixer.startLoop(bpm, pattern);
    }

    public void stopLoop() {
        mixer.stopLoop();
    }

    public double[] latestSamples() {
        return tap.snapshot();
    }

    public int droppedNotes() {
        return dropped.get();
    }

    @Override
    public void close() throws InterruptedException {
        running = false;

        try {
            audioThread.join(2000);

            if (audioThread.isAlive()) {
                line.close();
                audioThread.join(2000);
            }
        } catch (InterruptedException ex) {
            line.close();
            throw ex;
        }

        if (audioThread.isAlive()) {
            throw new IllegalStateException(
                    "Audio thread did not stop");
        }

        if (failure != null) {
            throw new IllegalStateException(
                    "Audio engine failed", failure);
        }
    }
}
