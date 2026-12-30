package rtz;

import java.util.Objects;

public record InstrumentSettings(
        Oscillator.Waveform waveform,
        double pan,
        double holdSeconds,
        Adsr envelope) {

    public InstrumentSettings {
        Objects.requireNonNull(waveform);
        Objects.requireNonNull(envelope);

        if (!Double.isFinite(pan) || pan < -1 || pan > 1 ||
            !Double.isFinite(holdSeconds) ||
            holdSeconds <= 0 || holdSeconds > 10) {
            throw new IllegalArgumentException("Invalid instrument settings");
        }
    }

    public static InstrumentSettings defaults() {
        return new InstrumentSettings(
                Oscillator.Waveform.TRIANGLE, 0, 1.5,
                new Adsr(0.03, 0.15, 0.7, 0.3));
    }

    public Voice createVoice(int midiNote, int sampleRate) {
        return new Voice(waveform, midiNote, sampleRate,
                holdSeconds, envelope);
    }
}
