package racing.ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import racing.Main;
import racing.model.Race;
import racing.model.Rect;
import racing.model.Track;
import racing.model.TrackObject;
import racing.model.Vehicle;
import racing.model.VehicleFactory;

import java.util.HashSet;
import java.util.Set;

/** Scene 2: the race. Only drawing + input here; rules live in racing.model. */
public class RaceScene {
    private final Main app;
    private final String type1, type2;
    private final int laps;

    private final Scene scene;
    private final Canvas canvas = new Canvas(Track.WIDTH, Track.HEIGHT);
    private final Set<KeyCode> keys = new HashSet<>();
    private final Label[] hudText = { new Label(), new Label() };
    private final ProgressBar[] hudSpeed = { new ProgressBar(0), new ProgressBar(0) };
    private final Label timerLabel = new Label("0.00");
    private final VBox popup = new VBox(15);
    private final Label popupText = new Label();

    private Race race;
    private AnimationTimer timer;
    private boolean debug = false;

    public RaceScene(Main app, String type1, String type2, int laps) {
        this.app = app;
        this.type1 = type1;
        this.type2 = type2;
        this.laps = laps;

        StackPane root = new StackPane(canvas, buildHud(), buildPopup());
        scene = new Scene(root, Track.WIDTH, Track.HEIGHT);

        scene.setOnKeyPressed(e -> {
            keys.add(e.getCode());
            if (e.getCode() == KeyCode.C) debug = !debug;   // debug: show checkpoints
            e.consume();
        });
        scene.setOnKeyReleased(e -> { keys.remove(e.getCode()); e.consume(); });

        startRace();
    }

    // ------------------------------------------------------------ setup
    private void startRace() {
        if (timer != null) timer.stop();
        race = new Race(VehicleFactory.create(type1), VehicleFactory.create(type2), laps);
        keys.clear();
        popup.setVisible(false);

        timer = new AnimationTimer() {
            private long last = 0;
            @Override
            public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min((now - last) / 1e9, 0.05);
                last = now;
                readInput();
                race.update(dt);
                draw();
                updateHud();
                if (race.getState() == Race.State.FINISHED) { showWinner(); stop(); }
            }
        };
        timer.start();
    }

    private void readInput() {
        // both players are read every frame -> simultaneous keys work
        race.getControls(0).set(keys.contains(KeyCode.W), keys.contains(KeyCode.S),
                keys.contains(KeyCode.A), keys.contains(KeyCode.D));
        race.getControls(1).set(keys.contains(KeyCode.UP), keys.contains(KeyCode.DOWN),
                keys.contains(KeyCode.LEFT), keys.contains(KeyCode.RIGHT));
    }

    private BorderPane buildHud() {
        for (int i = 0; i < 2; i++) {
            hudText[i].setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
            hudSpeed[i].setPrefWidth(180);
        }
        VBox left = hudBox(hudText[0], hudSpeed[0], "#e74c3c");
        VBox right = hudBox(hudText[1], hudSpeed[1], "#3498db");
        timerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;"
                + "-fx-background-color: rgba(0,0,0,0.5); -fx-padding: 5 15 5 15; -fx-background-radius: 8;");

        HBox top = new HBox(timerLabel);
        top.setAlignment(Pos.CENTER);
        BorderPane wrapper = new BorderPane();
        wrapper.setPadding(new Insets(10));
        wrapper.setLeft(left);
        wrapper.setRight(right);
        wrapper.setTop(top);
        BorderPane.setAlignment(left, Pos.TOP_LEFT);
        BorderPane.setAlignment(right, Pos.TOP_RIGHT);
        wrapper.setPickOnBounds(false);
        return wrapper;
    }

    private VBox hudBox(Label text, ProgressBar bar, String color) {
        VBox b = new VBox(5, text, bar);
        b.setPadding(new Insets(8));
        b.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-background-radius: 8;"
                + "-fx-border-color: " + color + "; -fx-border-width: 0 0 0 5;");
        b.setMaxHeight(Pane.USE_PREF_SIZE);
        return b;
    }

    private VBox buildPopup() {
        popupText.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        popupText.setTextAlignment(TextAlignment.CENTER);
        Button restart = new Button("Restart");
        Button menu = new Button("Back to Menu");
        restart.setOnAction(e -> startRace());
        menu.setOnAction(e -> { timer.stop(); app.showSelection(); });
        HBox buttons = new HBox(15, restart, menu);
        buttons.setAlignment(Pos.CENTER);
        popup.getChildren().addAll(popupText, buttons);
        popup.setAlignment(Pos.CENTER);
        popup.setMaxSize(420, 220);
        popup.setStyle("-fx-background-color: rgba(20,20,20,0.9); -fx-background-radius: 15;");
        popup.setVisible(false);
        return popup;
    }

    // ------------------------------------------------------------ HUD
    private void updateHud() {
        for (int i = 0; i < 2; i++) {
            Vehicle v = race.getVehicle(i);
            int lap = Math.min(v.getLap() + 1, race.getTotalLaps());
            hudText[i].setText(String.format("Player %d - %s%nLap %d/%d     %3.0f km/h",
                    i + 1, v.getName(), lap, race.getTotalLaps(), Math.abs(v.getSpeed()) * 0.5));
            hudSpeed[i].setProgress(Math.min(1.0, Math.abs(v.getSpeed()) / v.getMaxSpeed()));
        }
        timerLabel.setText(String.format("%.2f s", race.getRaceTime()));
    }

    private void showWinner() {
        int w = race.getWinner();
        popupText.setText(String.format("Player %d (%s) wins!%nTime: %.2f s",
                w + 1, race.getVehicle(w).getName(), race.getWinTime()));
        popup.setVisible(true);
    }

    // ------------------------------------------------------------ drawing
    private void draw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        Track t = race.getTrack();

        // grass
        g.setFill(Color.web("#3a8f3a"));
        g.fillRect(0, 0, Track.WIDTH, Track.HEIGHT);
        // road
        g.setFill(Color.web("#555555"));
        g.fillOval(Track.CX - Track.OUTER_RX, Track.CY - Track.OUTER_RY, Track.OUTER_RX * 2, Track.OUTER_RY * 2);
        g.setFill(Color.web("#3a8f3a"));
        g.fillOval(Track.CX - Track.INNER_RX, Track.CY - Track.INNER_RY, Track.INNER_RX * 2, Track.INNER_RY * 2);
        // borders
        g.setStroke(Color.WHITE);
        g.setLineWidth(4);
        g.strokeOval(Track.CX - Track.OUTER_RX, Track.CY - Track.OUTER_RY, Track.OUTER_RX * 2, Track.OUTER_RY * 2);
        g.strokeOval(Track.CX - Track.INNER_RX, Track.CY - Track.INNER_RY, Track.INNER_RX * 2, Track.INNER_RY * 2);

        drawFinishLine(g, t.getFinishLine());

        if (debug) {
            g.setStroke(Color.YELLOW);
            g.setLineWidth(2);
            g.setFont(Font.font(14));
            int n = 1;
            for (Rect r : t.getCheckpoints()) {
                g.strokeRect(r.getX(), r.getY(), r.getW(), r.getH());
                g.setFill(Color.YELLOW);
                g.fillText("CP" + n++, r.getX(), r.getY() - 3);
            }
        }

        for (TrackObject o : t.getObjects()) {
            if (o.isActive()) drawObject(g, o);
        }

        drawVehicle(g, race.getVehicle(0), Color.web("#e74c3c"));
        drawVehicle(g, race.getVehicle(1), Color.web("#3498db"));

        drawCountdown(g);
    }

    private void drawFinishLine(GraphicsContext g, Rect r) {
        double s = r.getW() / 2;
        for (int row = 0; row < r.getH() / s; row++) {
            for (int col = 0; col < 2; col++) {
                g.setFill((row + col) % 2 == 0 ? Color.WHITE : Color.BLACK);
                g.fillRect(r.getX() + col * s, r.getY() + row * s, s, s);
            }
        }
    }

    private void drawObject(GraphicsContext g, TrackObject o) {
        double x = o.getX(), y = o.getY(), w = o.getW(), h = o.getH();
        switch (o.getKind()) {
            case "obstacle":
                g.setFill(Color.ORANGE);
                g.fillPolygon(new double[]{x + w / 2, x, x + w}, new double[]{y, y + h, y + h}, 3);
                g.setFill(Color.WHITE);
                g.fillRect(x + w / 4, y + h * 0.55, w / 2, 4);
                break;
            case "boost":
                g.setFill(Color.web("#00e5ff"));
                g.fillRoundRect(x, y, w, h, 10, 10);
                g.setFill(Color.WHITE);
                g.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                g.fillText(">>>", x + 7, y + h - 7);
                break;
            case "oil":
                g.setFill(Color.web("#111111"));
                g.fillOval(x, y, w, h);
                g.setFill(Color.web("#2b2b6b", 0.7));
                g.fillOval(x + w * 0.2, y + h * 0.2, w * 0.35, h * 0.3);
                break;
            default:
                break;
        }
    }

    private void drawVehicle(GraphicsContext g, Vehicle v, Color color) {
        g.save();
        g.translate(v.getX(), v.getY());
        g.rotate(Math.toDegrees(v.getHeading()));   // rotates with the heading
        // body
        g.setFill(color);
        g.fillRoundRect(-22, -11, 44, 22, 8, 8);
        // windshield (front is +x)
        g.setFill(Color.web("#cfe9ff"));
        g.fillRect(4, -8, 10, 16);
        // wheels
        g.setFill(Color.BLACK);
        g.fillRect(-16, -14, 10, 4);
        g.fillRect(-16, 10, 10, 4);
        g.fillRect(8, -14, 10, 4);
        g.fillRect(8, 10, 10, 4);
        if (v.isBoosted()) {
            g.setFill(Color.ORANGE);
            g.fillPolygon(new double[]{-22, -36, -22}, new double[]{-6, 0, 6}, 3);
        }
        g.restore();
        if (v.isOutOfControl()) {
            g.setFill(Color.YELLOW);
            g.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            g.fillText("SKID!", v.getX() - 18, v.getY() - 22);
        }
    }

    private void drawCountdown(GraphicsContext g) {
        String text = null;
        if (race.getState() == Race.State.COUNTDOWN) {
            text = String.valueOf((int) Math.ceil(race.getCountdown()));
        } else if (race.getState() == Race.State.RUNNING && race.getRaceTime() < 0.8) {
            text = "GO!";
        }
        if (text != null) {
            g.setFont(Font.font("Arial", FontWeight.BOLD, 120));
            g.setFill(Color.WHITE);
            g.setStroke(Color.BLACK);
            g.setLineWidth(6);
            g.strokeText(text, Track.CX - 50, Track.CY + 40);
            g.fillText(text, Track.CX - 50, Track.CY + 40);
        }
    }

    public Scene getScene() { return scene; }
}
