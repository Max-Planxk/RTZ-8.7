package rtz;

public class AdsrTest {
    public static void main(String[] args) {
        Adsr env = new Adsr(0.1, 0.2, 0.5, 0.4);

        check("Attack", 0.5, env.level(0.05, 0.4));
        check("Peak", 1.0, env.level(0.1, 0.4));
        check("Decay", 0.75, env.level(0.2, 0.4));
        check("Sustain", 0.5, env.level(0.35, 0.4));
        check("Release", 0.25, env.level(0.6, 0.4));
        check("Silence", 0.0, env.level(0.9, 0.4));
        check("Early release", 0.25, env.level(0.25, 0.05));

        System.out.println("All 7 ADSR tests passed.");
    }

    private static void check(String name,
                              double expected, double actual) {
        if (!Double.isFinite(actual) ||
            Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError(name + ": " + actual);
        }
        System.out.println("PASS: " + name);
    }
}