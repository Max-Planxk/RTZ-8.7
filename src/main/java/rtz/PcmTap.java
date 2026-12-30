package rtz;

import java.util.concurrent.atomic.AtomicReference;

public class PcmTap {
    private final double[] window;
    private final AtomicReference<double[]> latest =
            new AtomicReference<>();
    private int position;

    public PcmTap(int size) {
        if (size < 2 || size > 16384 || (size & (size - 1)) != 0) {
            throw new IllegalArgumentException("Invalid FFT window size");
        }
        window = new double[size];
    }

    // Called only by the audio thread.
    public void accept(byte[] pcm, int frames) {
        if (frames < 0 || frames > pcm.length / 4) {
            throw new IllegalArgumentException("Invalid PCM buffer");
        }

        for (int i = 0; i < frames; i++) {
            int offset = i * 4;

            double left = decode(pcm, offset);
            double right = decode(pcm, offset + 2);
            window[position++] = (left + right) / 2.0;

            if (position == window.length) {
                latest.set(window.clone());
                position = 0;
            }
        }
    }

    private static double decode(byte[] pcm, int offset) {
        short sample = (short) ((pcm[offset] & 0xff)
                | ((pcm[offset + 1] & 0xff) << 8));
        return sample / 32768.0;
    }

    public double[] snapshot() {
        double[] samples = latest.get();
        return samples == null ? null : samples.clone();
    }
}
