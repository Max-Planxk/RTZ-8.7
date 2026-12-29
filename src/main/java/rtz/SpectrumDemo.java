package rtz;

import java.util.Locale;

public class SpectrumDemo {
    public static void main(String[] args) {
        int rate = 44100;
        int n = 4096;

        Oscillator.Waveform waveform = args.length == 0
                ? Oscillator.Waveform.SINE
                : Oscillator.Waveform.valueOf(
                    args[0].toUpperCase(Locale.ROOT));

        Oscillator osc = new Oscillator(waveform, 440, rate);
        double[] samples = new double[n];

        for (int i = 0; i < n; i++) {
            samples[i] = osc.nextSample();
        }

        double[] spectrum = SpectrumAnalyser.spectrum(samples);
        double resolution = (double) rate / n;
        int peak = SpectrumAnalyser.peakBin(spectrum);

        System.out.printf("Waveform: %s%n", waveform);
        System.out.printf("Resolution: %.2f Hz%n", resolution);
        System.out.printf("Dominant frequency: %.2f Hz%n",
                          peak * resolution);

        for (int h = 1; h <= 8; h++) {
            double frequency = 440.0 * h;
            int bin = (int) Math.round(frequency / resolution);
            double amplitude = spectrum[bin];
            int bars = (int) Math.min(40, amplitude * 30);
            System.out.printf("%5.0f Hz | %-40s %.3f%n",
                    frequency, "#".repeat(bars), amplitude);
        }
    }
}
