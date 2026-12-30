package rtz.ui;

import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.*;
import rtz.Adsr;
import rtz.InstrumentSettings;
import rtz.Oscillator;

public class InstrumentControls extends VBox {
    private final ComboBox<Oscillator.Waveform> waveform =
            new ComboBox<>();

    private final Slider attack = new Slider(0.005, 0.5, 0.03);
    private final Slider decay = new Slider(0.005, 0.5, 0.15);
    private final Slider sustain = new Slider(0, 1, 0.7);
    private final Slider release = new Slider(0.01, 1.5, 0.3);
    private final Slider hold = new Slider(0.1, 2.5, 1.5);
    private final Slider pan = new Slider(-1, 1, 0);

    public InstrumentControls() {
        setSpacing(10);
        setPadding(new Insets(18));
        setStyle("-fx-background-color: #20262c;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: #343c43;"
                + "-fx-border-radius: 8;");

        Label title = new Label("01  INSTRUMENT");
        title.setStyle("-fx-text-fill: #f3b65a; -fx-font-weight: bold;");

        waveform.getItems().setAll(Oscillator.Waveform.values());
        waveform.setValue(Oscillator.Waveform.TRIANGLE);
        waveform.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);

        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(50);
        ColumnConstraints second = new ColumnConstraints();
        second.setPercentWidth(50);
        grid.getColumnConstraints().addAll(column, second);

        grid.add(control("Attack (s)", attack), 0, 0);
        grid.add(control("Decay (s)", decay), 1, 0);
        grid.add(control("Sustain", sustain), 0, 1);
        grid.add(control("Release (s)", release), 1, 1);
        grid.add(control("Hold (s)", hold), 0, 2);
        grid.add(control("Pan", pan), 1, 2);

        getChildren().addAll(title, waveform, grid);
        setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(this, Priority.ALWAYS);
    }

    private VBox control(String name, Slider slider) {
        Label label = new Label();
        label.textProperty().bind(
                slider.valueProperty().asString(name + " %.2f"));
        label.setStyle("-fx-text-fill: #c0c6cd; -fx-font-size: 11;");
        slider.setMaxWidth(Double.MAX_VALUE);

        return new VBox(4, label, slider);
    }

    public InstrumentSettings snapshot() {
        return new InstrumentSettings(
                waveform.getValue(), pan.getValue(), hold.getValue(),
                new Adsr(attack.getValue(), decay.getValue(),
                         sustain.getValue(), release.getValue()));
    }
}
