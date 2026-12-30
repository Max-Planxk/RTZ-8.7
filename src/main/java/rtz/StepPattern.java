package rtz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class StepPattern {
    public record Note(int midiNote, Oscillator.Waveform waveform,
                       double pan, int gateSteps) {
        public Note {
            Objects.requireNonNull(waveform);
            if (midiNote < 0 || midiNote > 127 ||
                !Double.isFinite(pan) || pan < -1 || pan > 1 ||
                gateSteps < 1 || gateSteps > 16) {
                throw new IllegalArgumentException("Invalid note");
            }
        }
    }

    private final List<List<Note>> steps;

    public StepPattern() {
        steps = Collections.nCopies(StepSequencer.STEPS, List.of());
    }

    private StepPattern(List<List<Note>> steps) {
        this.steps = List.copyOf(steps);
    }

    public List<Note> notesAt(int step) {
        return steps.get(step);
    }

    public StepPattern withNote(int step, Note note) {
        Objects.requireNonNull(note);
        List<Note> notes = new ArrayList<>(notesAt(step));

        if (notes.size() >= 4) {
            throw new IllegalStateException("Step already full");
        }

        notes.add(note);
        List<List<Note>> copy = new ArrayList<>(steps);
        copy.set(step, List.copyOf(notes));
        return new StepPattern(copy);
    }

    public StepPattern clearStep(int step) {
        List<List<Note>> copy = new ArrayList<>(steps);
        copy.set(step, List.of());
        return new StepPattern(copy);
    }
}
