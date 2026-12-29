package rtz;

public class SpectrumAnalyserTest {
    public static void main(String[] args) {
        int n = 1024;
        int rate = 8192;
        double[] samples = new double[n];

        for (int i = 0; i < n; i++) {
            double t = (double) i / rate;
            samples[i] = 0.6 * Math.sin(2 * Math.PI * 512 * t)
                       + 0.2 * Math.sin(2 * Math.PI * 1024 * t);
        }

        double[] result = SpectrumAnalyser.spectrum(samples);

        check("Dominant bin", 64,
                SpectrumAnalyser.peakBin(result));
        check("512 Hz amplitude", 0.6, result[64]);
        check("1024 Hz amplitude", 0.2, result[128]);
        check("DC component", 0.0, result[0]);
        check("Silence", 0.0,
                SpectrumAnalyser.spectrum(new double[n])[64]);

        System.out.println("All 5 spectrum tests passed.");
    }

    private static void check(String name, double expected,
                              double actual) {
        if (!Double.isFinite(actual) ||
                Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError(name + ": " + actual);
        }
        System.out.println("PASS: " + name);
    }
}
