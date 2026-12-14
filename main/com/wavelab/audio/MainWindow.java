package com.wavelab.audio;

import java.io.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

public class MainWindow extends Application {

    private Stage stage;
    private AudioProject project;
    private AudioPlayer player;
    private PlaybackPanel playbackPanel;
    private EffectsPanel effectsPanel;
    private WaveformView waveform;
    private VBox centerPanel;
    private Label message;
    private Button exportButton;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        player = new AudioPlayer();
        playbackPanel = new PlaybackPanel(player);
        effectsPanel = new EffectsPanel();

        BorderPane root = new BorderPane();
        Label title = new Label("WaveLab Audio Editor");
        message = new Label("Import an audio file to get started.");
        Button importButton = new Button("Import Audio");
        exportButton = new Button("Export Audio");
        exportButton.setDisable(true);
        effectsPanel.getApplyButton().setDisable(true);
        HBox buttonBar = new HBox(10, importButton, exportButton);

        centerPanel = new VBox(15, title, message, buttonBar);
        centerPanel.setPadding(new Insets(15));
        playbackPanel.setPadding(new Insets(10));

        importButton.setOnAction(event -> importAudio());
        exportButton.setOnAction(event -> exportAudio());
        effectsPanel.getApplyButton().setOnAction(event -> applyEffects());

        root.setCenter(centerPanel);
        root.setRight(effectsPanel);
        root.setBottom(playbackPanel);
        Scene scene = new Scene(root, 1100, 650);
        stage.setTitle("WaveLab");
        stage.setScene(scene);
        stage.show();
    }

    private void importAudio() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Audio");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("WAV Audio", "*.wav"));
        File selected = chooser.showOpenDialog(stage);
        if (selected == null) {
            return;
        }

        try {
            AudioImporter importer = new AudioImporter();
            AudioBuffer buffer = importer.importAudio(selected.getAbsolutePath());
            AudioFile file = new AudioFile(selected.getName(), selected.getAbsolutePath());
            project = new AudioProject(file, buffer);

            showAudio(project.getProcessed());
            exportButton.setDisable(false);
            effectsPanel.getApplyButton().setDisable(false);
            message.setText("Loaded: " + selected.getName());
        } catch (IllegalArgumentException e) {
            message.setText("Could not import: " + e.getMessage());
        }
    }

    private void applyEffects() {
        if (project == null) {
            message.setText("Import audio first.");
            return;
        }

        try {
            project.reset();
            project.applyEffect(effectsPanel.getEffectChain());
            showAudio(project.getProcessed());
            message.setText("Effects applied.");
        } catch (IllegalArgumentException e) {
            message.setText("Could not apply effects: " + e.getMessage());
        }
    }

    private void exportAudio() {
        if (project == null) {
            message.setText("Import audio first.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Audio");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("WAV Audio", "*.wav"));
        File selected = chooser.showSaveDialog(stage);
        if (selected == null) {
            return;
        }

        String path = selected.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".wav")) {
            path = path + ".wav";
        }

        try {
            AudioExporter exporter = new AudioExporter();
            exporter.exportAudio(project.getProcessed(), path);
            message.setText("Exported to: " + path);
        } catch (IOException e) {
            message.setText("Error exporting audio.");
        }
    }

    private void showAudio(AudioBuffer buffer) {
        player.load(buffer);
        playbackPanel.updateDuration();

        centerPanel.getChildren().remove(waveform);
        waveform = new WaveformView(buffer);
        waveform.drawWaveform();
        centerPanel.getChildren().add(waveform);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
