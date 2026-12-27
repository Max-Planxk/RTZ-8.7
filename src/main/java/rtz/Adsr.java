package rtz;

public record Adsr(double attack, double decay,
                   double sustain, double release) {

    public Adsr {
        if (!Double.isFinite(attack) || attack <= 0 ||
            !Double.isFinite(decay) || decay <= 0 ||
            !Double.isFinite(sustain) ||
                sustain < 0 || sustain > 1 ||
            !Double.isFinite(release) || release <= 0) {
            throw new IllegalArgumentException("Invalid ADSR");
        }
    }

    private double heldLevel(double time) {
        if (time < attack) {
            return time / attack;
        }
        if (time < attack + decay) {
            double progress = (time - attack) / decay;
            return 1.0 - (1.0 - sustain) * progress;
        }
        return sustain;
    }

    public double level(double time, double noteOff) {
        if (time < 0) return 0;
        if (time < noteOff) return heldLevel(time);

        double progress = (time - noteOff) / release;
        return heldLevel(noteOff) *
                Math.max(0.0, 1.0 - progress);
    }
}