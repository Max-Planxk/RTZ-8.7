package rtz;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class StudioRenderer {
    private record LoopRequest(double bpm, StepPattern pattern) {}

    private final StereoMixer mixer = new StereoMixer();
    private final AtomicReference<LoopRequest> requested =
            new AtomicReference<>();

    private final int blockFrames;
    private LoopRequest current;
    private LoopRenderer loop;

    public StudioRenderer(int blockFrames) {
        if (blockFrames < 1 || blockFrames > 8192) {
            throw new IllegalArgumentException("Invalid block size");
        }
        this.blockFrames = blockFrames;
    }

    // UI thread: publish immutable transport settings.
    public void startLoop(double bpm, StepPattern pattern) {
        new StepSequencer(44100, bpm);
        requested.set(new LoopRequest(bpm, Objects.requireNonNull(pattern)));
    }

    public void stopLoop() {
        requested.set(null);
    }

    // Audio thread only.
    public boolean add(Voice voice, double pan) {
        return mixer.add(voice, pan);
    }

    public int render(byte[] pcm, int frames) {
        if (frames < 0 || frames > blockFrames || frames > pcm.length / 4) {
            throw new IllegalArgumentException("Invalid buffer");
        }

        LoopRequest next = requested.get();

        if (next != current) {
            current = next;
            loop = next == null ? null :
                new LoopRenderer(next.bpm(), next.pattern(),
                                 blockFrames, mixer);
        }

        if (loop == null) {
            mixer.render(pcm, frames);
            return 0;
        }

        long before = loop.droppedNotes();
        loop.render(pcm, frames);
        return (int)(loop.droppedNotes() - before);
    }
}
