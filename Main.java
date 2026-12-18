package racing;

import javafx.application.Application;
import javafx.stage.Stage;
import racing.ui.RaceScene;
import racing.ui.SelectionScene;

public class Main extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Top-Down Racing");
        stage.setResizable(false);
        showSelection();
        stage.show();
    }

    public void showSelection() {
        stage.setScene(new SelectionScene(this).getScene());
    }

    public void showRace(String vehicle1, String vehicle2, int laps) {
        stage.setScene(new RaceScene(this, vehicle1, vehicle2, laps).getScene());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
