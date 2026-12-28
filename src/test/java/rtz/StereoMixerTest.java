package rtz;

public class StereoMixerTest {
    private static Voice voice() {
        return new Voice(Oscillator.Waveform.TRIANGLE,
                69, 8000, 0.02,
                new Adsr(0.005, 0.005, 0.7, 0.005));
    }

    private static int peak(byte[] pcm, int channel) {
        int peak = 0;

        for (int i = channel * 2; i < pcm.length; i += 4) {
            short sample = (short) (
                (pcm[i] & 0xff) | ((pcm[i + 1] & 0xff) << 8));
            peak = Math.max(peak, Math.abs((int) sample));
        }

        return peak;
    }

    private static void checkPan(double pan) {
        StereoMixer mixer = new StereoMixer();
        mixer.add(voice(), pan);

        byte[] pcm = new byte[128 * 4];
        mixer.render(pcm, 128);

        int left = peak(pcm, 0);
        int right = peak(pcm, 1);

        boolean correct = pan == -1 ? left > 0 && right == 0
                : pan == 1 ? right > 0 && left == 0
                : left > 0 && Math.abs(left - right) <= 1;

        if (!correct) throw new AssertionError("Pan: " + pan);

        System.out.println("PASS: pan " + pan);
    }

    public static void main(String[] args) {
        checkPan(-1);
        checkPan(0);
        checkPan(1);

        StereoMixer mixer = new StereoMixer();

        for (int i = 0; i < 16; i++) {
            if (!mixer.add(voice(), 0)) {
                throw new AssertionError("Voice rejected early");
            }
        }

        if (mixer.add(voice(), 0)) {
            throw new AssertionError("Voice limit exceeded");
        }
        System.out.println("PASS: voice limit");

        mixer.render(new byte[320 * 4], 320);

        if (!mixer.add(voice(), 0)) {
            throw new AssertionError("Finished voices not removed");
        }
        System.out.println("PASS: voice cleanup");

        System.out.println("All 5 stereo mixer tests passed.");
    }
}
