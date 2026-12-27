package rtz;

import javax.sound.sampled.*;

public class InstrumentDemo {
    public static void main(String[] args) throws Exception {
        int rate = 44100;
        int block = 512;
        int frames = (int) (rate * 1.4);

        Adsr env = new Adsr(0.05, 0.15, 0.6, 0.4);

        Voice[] voices = {
            new Voice(Oscillator.Waveform.TRIANGLE,
                      60, rate, 1.0, env),
            new Voice(Oscillator.Waveform.TRIANGLE,
                      64, rate, 1.0, env),
            new Voice(Oscillator.Waveform.TRIANGLE,
                      67, rate, 1.0, env)
        };

        AudioFormat format =
            new AudioFormat(rate, 16, 1, true, false);

        byte[] pcm = new byte[block * 2];

        try (SourceDataLine line =
                 AudioSystem.getSourceDataLine(format)) {
            line.open(format, block * 2 * 4);
            line.start();

            for (int offset = 0; offset < frames;
                 offset += block) {
                int count = Math.min(block, frames - offset);

                for (int i = 0; i < count; i++) {
                    double mixed = 0;

                    for (Voice voice : voices) {
                        mixed += voice.nextSample();
                    }

                    short sample = (short) Math.round(
                        mixed / voices.length * 0.15
                        * Short.MAX_VALUE);

                    pcm[2 * i] = (byte) sample;
                    pcm[2 * i + 1] = (byte) (sample >> 8);
                }

                line.write(pcm, 0, count * 2);
            }
            line.drain();
        }

        System.out.println("Played 3 voices with ADSR.");
    }
}