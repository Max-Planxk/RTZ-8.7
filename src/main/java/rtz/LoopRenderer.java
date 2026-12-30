package rtz;

import java.util.Objects;

public class LoopRenderer {
    private static final int RATE = 44100;

    private final StepSequencer clock;
    private final StepPattern pattern;
    private final StereoMixer mixer;
    private final byte[] scratch;

    private long frame;
    private long nextStep;
    private long dropped;

    public LoopRenderer(double bpm, StepPattern pattern,
                        int blockFrames) {
        this(bpm, pattern, blockFrames, new StereoMixer());
    }

    public LoopRenderer(double bpm, StepPattern pattern,
                        int blockFrames, StereoMixer mixer) {
        this.mixer = Objects.requireNonNull(mixer);
        if (blockFrames < 1 || blockFrames > 8192) {
            throw new IllegalArgumentException("Invalid block size");
        }

        clock = new StepSequencer(RATE, bpm);
        this.pattern = Objects.requireNonNull(pattern);
        scratch = new byte[blockFrames * 4];
    }

    public void render(byte[] output, int frames) {
        if (frames < 0 || frames > scratch.length / 4 ||
                frames > output.length / 4) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        int offset = 0;

        while (offset < frames) {
            if (frame == clock.frameAtStep(nextStep)) {
                triggerStep();
                nextStep++;
            }

            long untilNext = clock.frameAtStep(nextStep) - frame;
            int count = (int) Math.min(frames - offset, untilNext);

            mixer.render(scratch, count);
            System.arraycopy(scratch, 0, output, offset * 4, count * 4);

            frame += count;
            offset += count;
        }
    }

    private void triggerStep() {
        int step = clock.patternIndex(nextStep);

        for (StepPattern.Note note : pattern.notesAt(step)) {
            double duration = (clock.frameAtStep(
                    nextStep + note.gateSteps()) - frame) / (double) RATE;

            Voice voice = new Voice(note.waveform(), note.midiNote(),
                    RATE, duration, new Adsr(0.005, 0.02, 0.7, 0.035));

            if (!mixer.add(voice, note.pan())) dropped++;
        }
    }

    public long framesRendered() {
        return frame;
    }

    public long droppedNotes() {
        return dropped;
    }
}
