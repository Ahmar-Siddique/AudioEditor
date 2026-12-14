package com.wavelab.audio;

package com.wavelab.audio;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

public class MainWindow extends Application {

    private Stage stage;
    private ProjectController controller;

    private void initialize() {

        controller = new ProjectController();

        Label title = new Label("WaveLab Audio Editor");
        Label pathLabel = new Label("Audio File Path:");
        TextField pathField = new TextField();
        pathField.setPromptText("Enter the path of a WAV file");

        Label status = new Label("No audio imported.");

        Button importButton = new Button("Import Audio");
        Button exitButton = new Button("Exit");

        importButton.setOnAction(e -> {

            String path = pathField.getText();

            if (path == null || path.trim().length() == 0) {
                status.setText("Please enter an audio file path.");
            }
            else {
                try {
                    controller.importAudio(path);
                    status.setText("Audio imported successfully.");
                }
                catch (IllegalArgumentException ex) {
                    status.setText("Import failed: " + ex.getMessage());
                }
                catch (Exception ex) {
                    status.setText("Something went wrong: " + ex.getMessage());
                }
            }
        });

        exitButton.setOnAction(e -> stage.close());

        GridPane layout = new GridPane();
        layout.setHgap(15);
        layout.setVgap(15);

        layout.add(title, 0, 0, 2, 1);
        layout.add(pathLabel, 0, 1);
        layout.add(pathField, 1, 1);
        layout.add(importButton, 1, 2);
        layout.add(status, 0, 3, 2, 1);
        layout.add(exitButton, 1, 4);

        Scene scene = new Scene(layout, 600, 300);

        stage.setTitle("WaveLab Audio Editor");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        initialize();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
