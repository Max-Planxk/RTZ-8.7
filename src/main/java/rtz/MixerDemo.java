package rtz;

import java.util.Scanner;
import java.util.Locale;

public class MixerDemo {
    public static void main(String[] args) throws Exception {
        System.out.println("RTZ 8.7 | Stereo Studio");

        try (AudioEngine engine = new AudioEngine();
             Scanner input = new Scanner(System.in)) {

            System.out.println("Commands: left, right, center, quit");

            while (input.hasNextLine()) {
                String command = input.nextLine().trim()
                        .toLowerCase(Locale.ROOT);

                if (command.equals("quit")) break;

                boolean accepted = switch (command) {
                    case "left" -> engine.trigger(60, -1);
                    case "center" -> engine.trigger(64, 0);
                    case "right" -> engine.trigger(67, 1);
                    default -> false;
                };

                System.out.println(accepted
                        ? "Queued: " + command
                        : "No note queued");
            }

            System.out.println("Dropped mixer notes: "
                    + engine.droppedNotes());
        }

        System.out.println("Audio engine stopped.");
    }
}
