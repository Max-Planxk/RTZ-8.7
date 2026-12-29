package rtz;

public class SpectrumAnalyser {
    public static double[] spectrum(double[] samples) {
        int n = samples.length;
        if (n < 2 || (n & (n - 1)) != 0) {
            throw new IllegalArgumentException("Power of two required");
        }

        double[] real = samples.clone();
        double[] imag = new double[n];

        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            while ((j & bit) != 0) {
                j ^= bit;
                bit >>= 1;
            }
            j ^= bit;
            if (i < j) {
                double temp = real[i];
                real[i] = real[j];
                real[j] = temp;
            }
        }

        for (int len = 2; len <= n; len *= 2) {
            int half = len / 2;
            for (int start = 0; start < n; start += len) {
                for (int j = 0; j < half; j++) {
                    double angle = -2 * Math.PI * j / len;
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);

                    int a = start + j;
                    int b = a + half;
                    double re = real[b] * cos - imag[b] * sin;
                    double im = real[b] * sin + imag[b] * cos;

                    real[b] = real[a] - re;
                    imag[b] = imag[a] - im;
                    real[a] += re;
                    imag[a] += im;
                }
            }
            if (len == n) break;
        }

        double[] result = new double[n / 2 + 1];
        for (int k = 0; k < result.length; k++) {
            double scale = (k == 0 || k == n / 2)
                    ? 1.0 / n : 2.0 / n;
            result[k] = Math.hypot(real[k], imag[k]) * scale;
        }
        return result;
    }

    public static int peakBin(double[] spectrum) {
        int peak = 0;
        for (int k = 1; k < spectrum.length; k++) {
            if (spectrum[k] > spectrum[peak]) peak = k;
        }
        return peak;
    }
}
