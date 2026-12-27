package rtz;

import javax.sound.sampled.*;
import java.util.Locale;

public class LiveDemo {
    private static final int SAMPLE_RATE = 44100;
    private static final int BLOCK_FRAMES = 512;
    private static final int TOTAL_FRAMES = SAMPLE_RATE * 2;

    public static void main(String[] args) throws Exception {
        Oscillator.Waveform waveform = args.length == 0
                ? Oscillator.Waveform.SINE
                : Oscillator.Waveform.valueOf(
                    args[0].toUpperCase(Locale.ROOT));

        Oscillator oscillator = new Oscillator(
                waveform, 440.0, SAMPLE_RATE);

        AudioFormat format = new AudioFormat(
                SAMPLE_RATE, 16, 1, true, false);

        byte[] pcm = new byte[BLOCK_FRAMES * 2];

        try (SourceDataLine line =
                     AudioSystem.getSourceDataLine(format)) {
            line.open(format, BLOCK_FRAMES * 2 * 4);
            line.start();

            for (int offset = 0; offset < TOTAL_FRAMES;
                 offset += BLOCK_FRAMES) {

                int count = Math.min(BLOCK_FRAMES,
                        TOTAL_FRAMES - offset);

                for (int i = 0; i < count; i++) {
                    int frame = offset + i;

                    double fade = Math.min(1.0,
                        Math.min(frame, TOTAL_FRAMES - 1 - frame)
                            / (SAMPLE_RATE * 0.01));

                    short sample = (short) Math.round(
                        oscillator.nextSample() * 0.10
                        * fade * Short.MAX_VALUE);

                    pcm[2 * i] = (byte) sample;
                    pcm[2 * i + 1] = (byte) (sample >> 8);
                }

                line.write(pcm, 0, count * 2);
            }

            line.drain();
        }

        System.out.println("Played " + waveform + " at 440 Hz");
    }
}