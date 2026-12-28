package rtz;

import java.util.ArrayList;
import java.util.List;

public class StereoMixer {
    private static final int MAX_VOICES = 16;

    private record Channel(Voice voice,
                           double leftGain, double rightGain) {}

    private final List<Channel> channels = new ArrayList<>();

    public boolean add(Voice voice, double pan) {
        if (!Double.isFinite(pan) || pan < -1 || pan > 1) {
            throw new IllegalArgumentException("Invalid pan");
        }

        if (channels.size() >= MAX_VOICES) return false;

        double angle = (pan + 1) * Math.PI / 4;
        double gain = 0.05;

        channels.add(new Channel(voice,
                gain * Math.cos(angle),
                gain * Math.sin(angle)));
        return true;
    }

    public void render(byte[] pcm, int frames) {
        if (frames < 0 || frames > pcm.length / 4) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        for (int i = 0; i < frames; i++) {
            double left = 0;
            double right = 0;

            for (int j = 0; j < channels.size(); j++) {
                Channel channel = channels.get(j);
                double sample = channel.voice().nextSample();

                left += sample * channel.leftGain();
                right += sample * channel.rightGain();
            }

            writeSample(pcm, i * 4, left);
            writeSample(pcm, i * 4 + 2, right);
        }

        channels.removeIf(c -> c.voice().isFinished());
    }

    private static void writeSample(byte[] pcm,
                                    int offset, double value) {
        double clipped = Math.max(-1.0, Math.min(1.0, value));
        short sample = (short) Math.round(clipped * Short.MAX_VALUE);
        pcm[offset] = (byte) sample;
        pcm[offset + 1] = (byte) (sample >> 8);
    }
}
