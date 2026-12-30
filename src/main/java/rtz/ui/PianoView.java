package rtz.ui;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import java.util.function.IntConsumer;

public class PianoView extends Pane {
    private final Button[] white = new Button[8];
    private final Button[] black = new Button[5];

    private static final int[] WHITE = {60, 62, 64, 65, 67, 69, 71, 72};
    private static final int[] BLACK = {61, 63, 66, 68, 70};
    private static final int[] AFTER = {0, 1, 3, 4, 5};
    private static final String[] LABELS =
            {"C4", "D4", "E4", "F4", "G4", "A4", "B4", "C5"};

    public PianoView(IntConsumer onNote) {
        setMinHeight(150);
        setPrefHeight(180);

        for (int i = 0; i < white.length; i++) {
            final int note = WHITE[i];
            Button key = new Button(LABELS[i]);
            key.setStyle("-fx-background-color: #e9e5da;"
                    + "-fx-text-fill: #1b2026;"
                    + "-fx-border-color: #33383e;"
                    + "-fx-background-radius: 0 0 5 5;"
                    + "-fx-alignment: bottom-center;");
            key.setOnAction(e -> onNote.accept(note));
            key.setFocusTraversable(false);
            white[i] = key;
            getChildren().add(key);
        }

        for (int i = 0; i < black.length; i++) {
            final int note = BLACK[i];
            Button key = new Button();
            key.setStyle("-fx-background-color: #171c22;"
                    + "-fx-border-color: #06080a;"
                    + "-fx-background-radius: 0 0 4 4;");
            key.setAccessibleText("MIDI note " + note);
            key.setOnAction(e -> onNote.accept(note));
            key.setFocusTraversable(false);
            black[i] = key;
            getChildren().add(key);
        }
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth() / white.length;
        double h = getHeight();

        for (int i = 0; i < white.length; i++) {
            white[i].resizeRelocate(i * w, 0, w, h);
        }

        double bw = w * 0.56;

        for (int i = 0; i < black.length; i++) {
            double x = (AFTER[i] + 1) * w - bw / 2;
            black[i].resizeRelocate(x, 0, bw, h * 0.60);
        }
    }
}
