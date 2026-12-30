package rtz.ui;

import java.util.function.Supplier;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import rtz.SpectrumAnalyser;

public final class AnalyserView extends VBox {
    private static final int RATE = 44100;
    private static final double MAX_HZ = 5000;

    private final Canvas canvas = new Canvas(320, 245);
    private final Label reading = new Label("Waiting for audio");
    private final Supplier<double[]> source;
    private final Timeline timer;

    public AnalyserView(Supplier<double[]> source) {
        this.source = source;

        setSpacing(10);
        setPadding(new Insets(12));
        setMinWidth(290);
        setPrefWidth(360);
        setMaxWidth(Double.MAX_VALUE);
        setStyle("-fx-background-color: #20262c; -fx-background-radius: 8;");
        HBox.setHgrow(this, Priority.ALWAYS);

        Label heading = new Label("02  SIGNAL ANALYSER");
        heading.setStyle("-fx-text-fill: #f3b65a; -fx-font-weight: bold;");
        reading.setStyle("-fx-text-fill: #b8c2cc;");

        getChildren().addAll(heading, canvas, reading);

        widthProperty().addListener((obs, old, value) ->
            canvas.setWidth(Math.max(1, value.doubleValue() - 24)));

        timer = new Timeline(new KeyFrame(Duration.millis(100), e -> refresh()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void refresh() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();

        gc.setFill(Color.web("#101418"));
        gc.fillRect(0, 0, w, canvas.getHeight());

        gc.setFill(Color.web("#9caab5"));
        gc.fillText("WAVEFORM  /  AUTO SCALE", 8, 16);
        gc.fillText("SPECTRUM  /  dBFS", 8, 126);

        gc.setStroke(Color.web("#34404a"));
        gc.strokeLine(0, 65, w, 65);
        gc.strokeLine(0, 221, w, 221);

        double[] samples = source.get();
        if (samples == null || samples.length < 2) {
            reading.setText("Play a note to analyse");
            return;
        }

        int count = Math.min(512, samples.length);
        double peak = 0;

        for (int i = 0; i < count; i++) {
            peak = Math.max(peak, Math.abs(samples[i]));
        }

        double scale = Math.max(0.01, peak);
        gc.setStroke(Color.web("#63e6be"));
        gc.setLineWidth(1.4);

        gc.beginPath();
        for (int i = 0; i < count; i++) {
            double x = i * w / (count - 1);
            double y = 65 - samples[i] / scale * 37;
            if (i == 0) gc.moveTo(x, y);
            else gc.lineTo(x, y);
        }
        gc.stroke();

        // Hann window reduces spectral leakage.
        double[] windowed = new double[samples.length];
        double sum = 0;
        for (int i = 0; i < samples.length; i++) {
            double weight = 0.5 - 0.5 * Math.cos(
                2 * Math.PI * i / (samples.length - 1));
            windowed[i] = samples[i] * weight;
            sum += weight;
        }
        for (int i = 0; i < windowed.length; i++) {
            windowed[i] *= windowed.length / sum;
        }

        double[] spectrum = SpectrumAnalyser.spectrum(windowed);
        double binHz = (double) RATE / samples.length;
        int limit = Math.min(spectrum.length - 1, (int)(MAX_HZ / binHz));
        int strongest = 1;

        gc.setStroke(Color.web("#f3b65a"));
        gc.setLineWidth(1);

        for (int i = 1; i <= limit; i++) {
            if (spectrum[i] > spectrum[strongest]) strongest = i;
            double db = 20 * Math.log10(Math.max(1e-8, spectrum[i]));
            double height = Math.max(0, Math.min(1, (db + 80) / 80)) * 83;
            double x = i * binHz / MAX_HZ * w;
            gc.strokeLine(x, 221, x, 221 - height);
        }

        gc.setFill(Color.web("#9caab5"));
        gc.fillText("0", 5, 238);
        gc.fillText("2.5k", w / 2 - 12, 238);
        gc.fillText("5kHz", w - 35, 238);

        reading.setText(spectrum[strongest] < 0.0001
            ? "Silence"
            : String.format("Peak: %.1f Hz | Level: %.3f",
                strongest * binHz, peak));
    }

    public void stop() {
        timer.stop();
    }
}
