package rtz;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.File;

public class ToneDemo {
    public static void main(String[] args) throws Exception {
        int sampleRate = 44100;
        double frequency = 440.0;
        double amplitude = 0.15;
        int frames = sampleRate * 2;

        byte[] pcm = new byte[frames * 2];

        for (int i = 0; i < frames; i++) {
            double t = (double) i / sampleRate;

            // Smooth the edges to avoid clicks.
            double fade = Math.min(1.0,
                    Math.min(i, frames - 1 - i)
                    / (sampleRate * 0.01));

            double wave = amplitude * fade *
                    Math.sin(2 * Math.PI * frequency * t);

            short sample = (short) Math.round(
                    wave * Short.MAX_VALUE);

            // Store a 16-bit sample in little-endian order.
            pcm[i * 2] = (byte) sample;
            pcm[i * 2 + 1] = (byte) (sample >> 8);
        }

        AudioFormat format = new AudioFormat(
                sampleRate, 16, 1, true, false);

        File output = new File("test-tone.wav");

        try (AudioInputStream stream = new AudioInputStream(
                new ByteArrayInputStream(pcm), format, frames)) {
            AudioSystem.write(
                    stream, AudioFileFormat.Type.WAVE, output);
        }

        System.out.println("Generated: " + output.getName());
        System.out.println("Frequency: " + frequency + " Hz");
        System.out.println("Samples: " + frames);
    }
}