package rtz;

public class OscillatorTest {
    public static void main(String[] args) {
        check(Oscillator.Waveform.SINE, 0, 1, 0, -1, 0);
        check(Oscillator.Waveform.SQUARE, 1, 1, -1, -1, 1);
        check(Oscillator.Waveform.TRIANGLE, -1, 0, 1, 0, -1);
        check(Oscillator.Waveform.SAWTOOTH, -1, -0.5, 0, 0.5, -1);

        System.out.println("All 4 oscillator tests passed.");
    }

    private static void check(Oscillator.Waveform waveform,
                              double... expected) {
        // Four samples per cycle for simple mathematical testing.
        Oscillator osc = new Oscillator(waveform, 2.0, 8);

        for (double value : expected) {
            double actual = osc.nextSample();

            if (Math.abs(actual - value) > 1e-9) {
                throw new AssertionError(
                    waveform + ": expected " + value +
                    ", got " + actual);
            }
        }
        System.out.println("PASS: " + waveform);
    }
}