
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow extends Application {
    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        Label title = new Label("WaveLab Audio Editor");
        Label message = new Label("Import an audio file to get started.");
        VBox centerPanel = new VBox(15, title, message);
        EffectsPanel effectsPanel = new EffectsPanel();
        root.setCenter(centerPanel);
        root.setRight(effectsPanel);
        Scene scene = new Scene(root, 1000, 600);
        stage.setTitle("WaveLab");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
