package rtz;

public class Oscillator {
    public enum Waveform {
        SINE, SQUARE, TRIANGLE, SAWTOOTH
    }

    private final Waveform waveform;
    private final double phaseStep;
    private double phase = 0.0;

    public Oscillator(Waveform waveform,
                      double frequency, int sampleRate) {
        if (sampleRate <= 0 ||
                !Double.isFinite(frequency) ||
                frequency <= 0 ||
                frequency >= sampleRate / 2.0) {
            throw new IllegalArgumentException("Invalid frequency or sample rate");
        }

        this.waveform = java.util.Objects.requireNonNull(waveform);
        this.phaseStep = frequency / sampleRate;
    }

    public double nextSample() {
        double sample = switch (waveform) {
            case SINE -> Math.sin(2 * Math.PI * phase);
            case SQUARE -> phase < 0.5 ? 1.0 : -1.0;
            case TRIANGLE -> 1.0 - 4.0 * Math.abs(phase - 0.5);
            case SAWTOOTH -> 2.0 * phase - 1.0;
        };

        phase += phaseStep;
        phase -= Math.floor(phase);

        return sample;
    }
}