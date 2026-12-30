package rtz;

public class InstrumentSettingsTest {
    public static void main(String[] args) {
        InstrumentSettings settings = InstrumentSettings.defaults();

        check("Default waveform",
                settings.waveform() == Oscillator.Waveform.TRIANGLE);
        check("Default pan", settings.pan() == 0);

        Voice voice = settings.createVoice(69, 44100);
        check("Creates active voice", !voice.isFinished());

        try {
            new InstrumentSettings(Oscillator.Waveform.SINE,
                    2, 1, settings.envelope());
            throw new AssertionError("Invalid pan accepted");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Reject invalid pan");
        }

        try {
            new InstrumentSettings(Oscillator.Waveform.SINE,
                    0, 0, settings.envelope());
            throw new AssertionError("Invalid duration accepted");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: Reject invalid duration");
        }

        System.out.println("All 5 instrument settings tests passed.");
    }

    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }
}
