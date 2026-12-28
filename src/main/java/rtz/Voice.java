package rtz;

public class Voice {
    private final Oscillator oscillator;
    private final Adsr envelope;
    private final int sampleRate;
    private final double holdSeconds;

    private long frame = 0;

    public Voice(Oscillator.Waveform waveform,
                 int midiNote, int sampleRate,
                 double holdSeconds, Adsr envelope) {
        if (midiNote < 0 || midiNote > 127 ||
            !Double.isFinite(holdSeconds) || holdSeconds <= 0) {
            throw new IllegalArgumentException("Invalid note");
        }

        double frequency =
            440.0 * Math.pow(2.0, (midiNote - 69) / 12.0);

        this.oscillator = new Oscillator(
                waveform, frequency, sampleRate);

        this.envelope = java.util.Objects.requireNonNull(envelope);
        this.sampleRate = sampleRate;
        this.holdSeconds = holdSeconds;
    }

    public double nextSample() {
        double time = (double) frame++ / sampleRate;
        return oscillator.nextSample() *
                envelope.level(time, holdSeconds);
    }
    public boolean isFinished() {
    return (double) frame / sampleRate
            >= holdSeconds + envelope.release();
}
}