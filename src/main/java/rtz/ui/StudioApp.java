package rtz.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import rtz.AudioEngine;
import java.util.HashSet;
import java.util.Set;

public class StudioApp extends Application {
    private AudioEngine engine;
    private InstrumentControls controls;
    private AnalyserView analyser;
    private final Label status = new Label("Ready");
    private final Set<KeyCode> held = new HashSet<>();

    @Override
    public void start(Stage stage) {
        VBox root = new VBox(16);
        root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color: #111417;");

        Label title = new Label("RTZ / 8.7");
        title.setStyle("-fx-font-size: 32; -fx-font-weight: bold;"
                + "-fx-text-fill: #f3b65a;");

        Label subtitle = new Label("DIGITAL SYNTHESIZER STUDIO");
        subtitle.setStyle("-fx-text-fill: #bac1c9; -fx-font-size: 12;");

        controls = new InstrumentControls();
        analyser = new AnalyserView(() -> engine == null ? null : engine.latestSamples());

        HBox modules = new HBox(14,
                controls,
                analyser,
                panel("03  MIXER", "Stereo channels"));

        VBox sequencer = panel("04  SEQUENCER", "16-step pattern");
        VBox keyboard = panel("05  KEYBOARD",
                "A W S E D F T G Y H U J K");

        PianoView piano = new PianoView(this::playNote);
        keyboard.getChildren().add(piano);
        VBox.setVgrow(piano, Priority.ALWAYS);
        VBox.setVgrow(keyboard, Priority.ALWAYS);

        status.setStyle("-fx-text-fill: #bac1c9;");

        root.getChildren().addAll(title, subtitle,
                modules, sequencer, keyboard, status);

        javafx.scene.control.ScrollPane scroll =
                new javafx.scene.control.ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background: #111417;");
        Scene scene = new Scene(scroll, 1100, 820);

        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            int note = midiFor(event.getCode());
            if (note >= 0) {
                if (held.add(event.getCode())) playNote(note);
                event.consume();
            }
        });

        scene.addEventFilter(KeyEvent.KEY_RELEASED,
                event -> held.remove(event.getCode()));

        stage.focusedProperty().addListener((obs, oldValue, focused) -> {
            if (!focused) held.clear();
        });

        stage.setTitle("RTZ 8.7 | Studio");
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(640);
        stage.show();
    }

    private int midiFor(KeyCode code) {
        return switch (code) {
            case A -> 60;
            case W -> 61;
            case S -> 62;
            case E -> 63;
            case D -> 64;
            case F -> 65;
            case T -> 66;
            case G -> 67;
            case Y -> 68;
            case H -> 69;
            case U -> 70;
            case J -> 71;
            case K -> 72;
            default -> -1;
        };
    }

    private void playNote(int note) {
        try {
            if (engine == null) engine = new AudioEngine();

            boolean accepted = engine.trigger(note, controls.snapshot());

            status.setText(accepted
                    ? "Queued MIDI note " + note
                    : "Audio queue unavailable");
        } catch (Exception ex) {
            status.setText("Audio error: " + ex.getMessage());
        }
    }

    private VBox panel(String heading, String description) {
        Label title = new Label(heading);
        title.setStyle("-fx-text-fill: #f3b65a; -fx-font-weight: bold;");

        Label text = new Label(description);
        text.setStyle("-fx-text-fill: #c0c6cd;");

        VBox box = new VBox(14, title, text);
        box.setPadding(new Insets(22));
        box.setStyle("-fx-background-color: #20262c;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: #343c43;"
                + "-fx-border-radius: 8;");
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMinHeight(110);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    @Override
    public void stop() throws Exception {
        if (analyser != null) analyser.stop();
        if (engine != null) engine.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
