package rtz.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class StudioApp extends Application {
    @Override
    public void start(Stage stage) {
        VBox root = new VBox(18);
        root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color: #111417;");

        Label title = new Label("RTZ / 8.7");
        title.setStyle("-fx-font-size: 32; -fx-font-weight: bold;"
                + "-fx-text-fill: #f3b65a;");

        Label subtitle = new Label("DIGITAL SYNTHESIZER STUDIO");
        subtitle.setStyle("-fx-text-fill: #bac1c9; -fx-font-size: 12;");

        HBox modules = new HBox(14,
                panel("01  OSCILLATORS", "Waveform controls"),
                panel("02  ANALYSER", "FFT spectrum"),
                panel("03  MIXER", "Stereo channels"));

        VBox sequencer = panel("04  SEQUENCER", "16-step pattern");
        VBox keyboard = panel("05  KEYBOARD", "Polyphonic instruments");

        root.getChildren().addAll(title, subtitle,
                modules, sequencer, keyboard);

        VBox.setVgrow(keyboard, Priority.ALWAYS);

        stage.setTitle("RTZ 8.7 | Studio");
        stage.setScene(new Scene(root, 1000, 600));
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.show();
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

    public static void main(String[] args) {
        launch(args);
    }
}
