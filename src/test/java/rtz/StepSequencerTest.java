package rtz;

public class StepSequencerTest {
    public static void main(String[] args) {
        StepSequencer seq = new StepSequencer(44100, 120);

        check("Start", 0, seq.frameAtStep(0));
        check("First step", 5513, seq.frameAtStep(1));
        check("Second step", 11025, seq.frameAtStep(2));
        check("One beat", 22050, seq.frameAtStep(4));
        check("One bar", 88200, seq.frameAtStep(16));
        check("Two bars", 176400, seq.frameAtStep(32));
        check("Loop resets", 0, seq.patternIndex(16));
        check("Next step", 1, seq.patternIndex(17));

        System.out.println("All 8 sequencer timing tests passed.");
    }

    private static void check(String name, long expected,
                              long actual) {
        if (expected != actual) {
            throw new AssertionError(name + ": " + actual);
        }
        System.out.println("PASS: " + name);
    }
}
