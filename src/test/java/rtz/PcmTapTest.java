package rtz;

public class PcmTapTest {
    public static void main(String[] args) {
        PcmTap tap = new PcmTap(4);

        check("Initially empty", tap.snapshot() == null);

        // Left = +0.5, right = +0.5 on each stereo frame.
        byte[] block = {0, 64, 0, 64, 0, 64, 0, 64};

        tap.accept(block, 2);
        check("Waits for full window", tap.snapshot() == null);

        tap.accept(block, 2);
        double[] snapshot = tap.snapshot();

        check("Correct window length", snapshot.length == 4);
        check("Stereo PCM decoded", snapshot[0] == 0.5);

        snapshot[0] = 99;
        check("Snapshot isolated", tap.snapshot()[0] == 0.5);

        tap.accept(new byte[16], 4);
        check("Silence replaces old window", tap.snapshot()[0] == 0);

        System.out.println("All 6 PCM tap tests passed.");
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
}
