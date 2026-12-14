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
    private Button zoomInButton;
    private Button zoomOutButton;
    private int zoomLevel = 1;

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
        zoomInButton = new Button("Zoom In");
        zoomOutButton = new Button("Zoom Out");
        zoomInButton.setDisable(true);
        zoomOutButton.setDisable(true);
        HBox buttonBar = new HBox(10, importButton, exportButton, zoomInButton, zoomOutButton);

        centerPanel = new VBox(15, title, message, buttonBar);
        centerPanel.setPadding(new Insets(15));
        playbackPanel.setPadding(new Insets(10));

        importButton.setOnAction(event -> importAudio());
        exportButton.setOnAction(event -> exportAudio());
        zoomInButton.setOnAction(event -> zoomIn());
        zoomOutButton.setOnAction(event -> zoomOut());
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

        zoomLevel = 1;
        zoomInButton.setDisable(false);
        zoomOutButton.setDisable(false);
    }

    // Doubles the zoom, but stops before there are fewer frames than pixels to draw (the canvas is 800 wide)
    private void zoomIn() {
        if (waveform == null) {
            return;
        }
        int nextZoom = zoomLevel * 2;
        if (project.getProcessed().getLength() / nextZoom < 800) {
            message.setText("Cannot zoom in any further.");
            return;
        }
        zoomLevel = nextZoom;
        waveform.setZoomLevel(zoomLevel);
        message.setText("Zoom: " + zoomLevel + "x (showing the start of the audio)");
    }

    // Halves the zoom, down to 1x which shows the whole audio
    private void zoomOut() {
        if (waveform == null) {
            return;
        }
        if (zoomLevel == 1) {
            message.setText("Already showing the whole audio.");
            return;
        }
        zoomLevel = zoomLevel / 2;
        waveform.setZoomLevel(zoomLevel);
        message.setText("Zoom: " + zoomLevel + "x");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
