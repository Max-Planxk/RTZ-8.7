package rtz;

public class StudioRendererTest {
    private static boolean hasSignal(byte[] pcm, int channel) {
        for (int i = channel * 2; i < pcm.length; i += 4) {
            if (pcm[i] != 0 || pcm[i + 1] != 0) return true;
        }
        return false;
    }

    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        StudioRenderer renderer = new StudioRenderer(512);
        byte[] pcm = new byte[512 * 4];

        renderer.render(pcm, 512);
        check("Idle silence",
              !hasSignal(pcm, 0) && !hasSignal(pcm, 1));

        StepPattern pattern = new StepPattern().withNote(0,
            new StepPattern.Note(69, Oscillator.Waveform.SINE, -1, 1));

        renderer.startLoop(120, pattern);
        renderer.add(new Voice(Oscillator.Waveform.TRIANGLE,
            72, 44100, 0.1, new Adsr(0.005, 0.02, 0.7, 0.035)), 1);

        renderer.render(pcm, 512);
        check("Sequencer reaches left channel", hasSignal(pcm, 0));
        check("Manual note reaches right channel", hasSignal(pcm, 1));

        renderer.stopLoop();
        for (int i = 0; i < 100; i++) renderer.render(pcm, 512);
        check("Stop returns to silence",
              !hasSignal(pcm, 0) && !hasSignal(pcm, 1));

        renderer.startLoop(120, pattern);
        renderer.render(pcm, 512);
        check("Loop restarts", hasSignal(pcm, 0) && !hasSignal(pcm, 1));

        System.out.println("All 5 studio renderer tests passed.");
    }
}
