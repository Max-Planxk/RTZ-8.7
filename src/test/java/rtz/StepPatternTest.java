package rtz;

public class StepPatternTest {
    public static void main(String[] args) {
        StepPattern empty = new StepPattern();
        StepPattern.Note note = new StepPattern.Note(
                60, Oscillator.Waveform.SINE, 0, 1);

        StepPattern one = empty.withNote(0, note);
        StepPattern two = one.withNote(0, note);

        check("Empty pattern", empty.notesAt(0).isEmpty());
        check("Insert note", one.notesAt(0).size() == 1);
        check("Polyphonic step", two.notesAt(0).size() == 2);
        check("Original unchanged", one.notesAt(0).size() == 1);
        check("Other steps empty", two.notesAt(1).isEmpty());
        check("Clear step", two.clearStep(0).notesAt(0).isEmpty());
        check("Final step", empty.withNote(15, note)
                .notesAt(15).size() == 1);

        try {
            two.withNote(0, note).withNote(0, note).withNote(0, note);
            throw new AssertionError("Voice limit not enforced");
        } catch (IllegalStateException expected) {
            System.out.println("PASS: Step note limit");
        }

        System.out.println("All 8 pattern tests passed.");
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
}
