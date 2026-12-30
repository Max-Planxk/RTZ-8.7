package rtz;

import javax.sound.sampled.*;

public class LoopPlayer implements AutoCloseable {
    private static final int BLOCK = 512;
    private final double bpm;
    private final StepPattern pattern;

    private Thread worker;
    private SourceDataLine line;
    private volatile boolean playing;
    private volatile RuntimeException failure;

    public LoopPlayer(double bpm, StepPattern pattern) {
        new StepSequencer(44100, bpm);
        this.bpm = bpm;
        this.pattern = java.util.Objects.requireNonNull(pattern);
    }

    public synchronized void start() throws LineUnavailableException {
        if (worker != null && worker.isAlive()) return;
        if (failure != null) {
            throw new IllegalStateException("Playback failed", failure);
        }

        LoopRenderer renderer = new LoopRenderer(bpm, pattern, BLOCK);
        AudioFormat format = new AudioFormat(44100, 16, 2, true, false);

        line = AudioSystem.getSourceDataLine(format);
        line.open(format, BLOCK * 4 * 4);

        playing = true;
        worker = new Thread(() -> play(renderer), "rtz-loop");
        worker.start();
    }

    private void play(LoopRenderer renderer) {
        byte[] pcm = new byte[BLOCK * 4];

        try {
            line.start();

            while (playing) {
                renderer.render(pcm, BLOCK);
                int written = line.write(pcm, 0, pcm.length);

                if (playing && written != pcm.length) {
                    throw new IllegalStateException("Incomplete audio write");
                }
            }

            line.drain();
        } catch (RuntimeException ex) {
            if (playing) failure = ex;
        } finally {
            playing = false;
            line.close();
        }
    }

    public synchronized void stop() throws InterruptedException {
        playing = false;

        if (worker != null) {
            try {
                worker.join(2000);

                if (worker.isAlive()) {
                    line.close();
                    worker.join(2000);
                }
            } catch (InterruptedException ex) {
                line.close();
                throw ex;
            }

            if (worker.isAlive()) {
                throw new IllegalStateException("Playback thread did not stop");
            }

            worker = null;
        }

        if (failure != null) {
            throw new IllegalStateException("Playback failed", failure);
        }
    }

    @Override
    public void close() throws InterruptedException {
        stop();
    }
}
