package rtz;

import java.util.Scanner;

public class LoopDemo {
    public static void main(String[] args) throws Exception {
        // Basic timing exercise: alternate the same test pitch
        // between the left and right channels.
        StepPattern pattern = new StepPattern()
            .withNote(0, new StepPattern.Note(
                    69, Oscillator.Waveform.SINE, -1, 1))
            .withNote(4, new StepPattern.Note(
                    69, Oscillator.Waveform.SINE, 1, 1))
            .withNote(8, new StepPattern.Note(
                    69, Oscillator.Waveform.SINE, -1, 1))
            .withNote(12, new StepPattern.Note(
                    69, Oscillator.Waveform.SINE, 1, 1));

        try (LoopPlayer player = new LoopPlayer(120, pattern);
             Scanner input = new Scanner(System.in)) {
            System.out.println("RTZ 8.7 | Sequencer (120 BPM)");
            System.out.println("Commands: start, stop, quit");

            while (input.hasNextLine()) {
                String command = input.nextLine().trim();
                if (command.equals("quit")) break;

                switch (command) {
                    case "start" -> {
                        player.start();
                        System.out.println("Loop playing");
                    }
                    case "stop" -> {
                        player.stop();
                        System.out.println("Loop stopped");
                    }
                    default -> System.out.println("Unknown command");
                }
            }
        }
        System.out.println("Player closed");
    }
}
