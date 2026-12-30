package rtz;

import java.util.Arrays;

public class LoopRendererTest {
    public static void main(String[] args) {
        StepPattern pattern = new StepPattern().withNote(1,
                new StepPattern.Note(69,
                        Oscillator.Waveform.SINE, 0, 1));

        byte[] a = render(pattern, 512);
        byte[] b = render(pattern, 257);

        check("Silence before first step",
                !nonzero(a, 0, 5513));
        check("Note begins within block",
                nonzero(a, 5513, 5632));
        check("Second loop triggers note",
                nonzero(a, 93713, 94208));
        check("Identical output across block sizes",
                Arrays.equals(a, b));

        System.out.println("All 4 loop renderer tests passed.");
    }

    private static byte[] render(StepPattern pattern, int block) {
        LoopRenderer renderer = new LoopRenderer(120, pattern, block);
        byte[] result = new byte[95000 * 4];
        byte[] buffer = new byte[block * 4];

        for (int offset = 0; offset < 95000; offset += block) {
            int count = Math.min(block, 95000 - offset);

            renderer.render(buffer, count);
            System.arraycopy(buffer, 0, result, offset * 4, count * 4);
        }

        if (renderer.framesRendered() != 95000 ||
                renderer.droppedNotes() != 0) {
            throw new AssertionError("Incorrect renderer state");
        }

        return result;
    }

    private static boolean nonzero(byte[] pcm, int from, int to) {
        for (int i = from * 4; i < to * 4; i++) {
            if (pcm[i] != 0) return true;
        }
        return false;
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
}
