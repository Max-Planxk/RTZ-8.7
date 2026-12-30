package rtz;

public class StepSequencer {
    public static final int STEPS = 16;
    private final double framesPerStep;

    public StepSequencer(int sampleRate, double bpm) {
        if (sampleRate <= 0 || !Double.isFinite(bpm)
                || bpm < 20 || bpm > 300) {
            throw new IllegalArgumentException("Invalid tempo or rate");
        }

        framesPerStep = sampleRate * 60.0 / (bpm * 4.0);
    }

    public long frameAtStep(long step) {
        if (step < 0) {
            throw new IllegalArgumentException("Negative step");
        }

        return Math.round(step * framesPerStep);
    }

    public int patternIndex(long step) {
        if (step < 0) {
            throw new IllegalArgumentException("Negative step");
        }

        return (int) (step % STEPS);
    }
}
