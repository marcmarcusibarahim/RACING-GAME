package racing.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import racing.Main;
import racing.model.Vehicle;
import racing.model.VehicleFactory;

/** Scene 1: vehicle + laps selection. */
public class SelectionScene {
    private final Scene scene;

    public SelectionScene(Main app) {
        Label title = new Label("TOP-DOWN RACING");
        title.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: white;");

        ComboBox<String> box1 = new ComboBox<>(FXCollections.observableArrayList(VehicleFactory.NAMES));
        ComboBox<String> box2 = new ComboBox<>(FXCollections.observableArrayList(VehicleFactory.NAMES));
        box1.getSelectionModel().select(0);
        box2.getSelectionModel().select(1);

        Label stats1 = statsLabel();
        Label stats2 = statsLabel();
        box1.setOnAction(e -> stats1.setText(describe(box1.getValue())));
        box2.setOnAction(e -> stats2.setText(describe(box2.getValue())));
        stats1.setText(describe(box1.getValue()));
        stats2.setText(describe(box2.getValue()));

        VBox p1 = playerBox("Player 1  (W A S D)", box1, stats1);
        VBox p2 = playerBox("Player 2  (Arrow keys)", box2, stats2);
        HBox players = new HBox(40, p1, p2);
        players.setAlignment(Pos.CENTER);

        ComboBox<Integer> laps = new ComboBox<>(FXCollections.observableArrayList(1, 3, 5));
        laps.getSelectionModel().select(1);
        Label lapsLabel = new Label("Number of laps:");
        lapsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        HBox lapsBox = new HBox(10, lapsLabel, laps);
        lapsBox.setAlignment(Pos.CENTER);

        Button start = new Button("Start Race");
        start.setStyle("-fx-font-size: 20px; -fx-background-color: #2ecc71; -fx-text-fill: white;");
        start.setOnAction(e -> app.showRace(box1.getValue(), box2.getValue(), laps.getValue()));

        VBox root = new VBox(25, title, players, lapsBox, start);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #2c3e50;");
        scene = new Scene(root, 1000, 700);
    }

    private VBox playerBox(String heading, ComboBox<String> box, Label stats) {
        Label l = new Label(heading);
        l.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 20px; -fx-font-weight: bold;");
        VBox v = new VBox(10, l, box, stats);
        v.setAlignment(Pos.TOP_CENTER);
        v.setPadding(new Insets(20));
        v.setPrefWidth(380);
        v.setStyle("-fx-background-color: #34495e; -fx-background-radius: 12;");
        return v;
    }

    private Label statsLabel() {
        Label l = new Label();
        l.setStyle("-fx-text-fill: white; -fx-font-size: 15px;");
        l.setWrapText(true);
        return l;
    }

    private String describe(String name) {
        Vehicle v = VehicleFactory.create(name);
        return String.format("Top speed: %.0f%nAcceleration: %.0f%nHandling: %.0f / 10%n%s",
                v.getMaxSpeed(), v.getAcceleration(), v.getHandling(), v.getSpecialEffect());
    }

    public Scene getScene() { return scene; }
}
