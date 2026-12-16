package com.wavelab.audio;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MainWindow extends Application {
    private Stage stage;
    private AudioProject project;
    private AudioEditor editor = new AudioEditor();
    private ProjectManager manager = new ProjectManager();
    private AudioPlayer player;
    private PlaybackPanel playback;
    private EffectsPanel effects;
    private WaveformView waveform;
    private VBox center;
    private HBox editBar;
    private Label message;
    private Button export, save, undo, zoomIn, zoomOut;
    private TextField start, end, split;
    private AudioBuffer remainder;
    private boolean remainderAfter;
    private int zoom = 1;
    private ArrayList<Snapshot> history = new ArrayList<>();

    public void start(Stage stage) {
        this.stage = stage;
        player = new AudioPlayer();
        playback = new PlaybackPanel(player);
        effects = new EffectsPanel();
        message = new Label("Import an audio file to get started.");
        Button importButton = new Button("Import");
        Button openButton = new Button("Open Project");
        export = new Button("Export");
        save = new Button("Save Project");
        undo = new Button("Undo");
        zoomIn = new Button("Zoom +");
        zoomOut = new Button("Zoom -");
        start = makeField("Start (s)");
        end = makeField("End (s)");
        split = makeField("Split at (s)");
        Button trim = new Button("Trim");
        Button splitButton = new Button("Split");
        Button merge = new Button("Merge");
        HBox toolbar = new HBox(8, importButton, openButton, export, save, undo, zoomIn, zoomOut);
        editBar = new HBox(8, start, end, trim, split, splitButton, merge);
        center = new VBox(12, new Label("WaveLab Audio Editor"), message, toolbar, editBar);
        center.setPadding(new Insets(15));
        playback.setPadding(new Insets(10));
        BorderPane root = new BorderPane();
        root.setCenter(center);
        root.setRight(effects);
        root.setBottom(playback);
        setAudioControls(false);
        undo.setDisable(true);
        importButton.setOnAction(e -> importAudio());
        openButton.setOnAction(e -> openProject());
        export.setOnAction(e -> exportAudio());
        save.setOnAction(e -> saveProject());
        undo.setOnAction(e -> undo());
        zoomIn.setOnAction(e -> zoomIn());
        zoomOut.setOnAction(e -> zoomOut());
        trim.setOnAction(e -> trimAudio());
        splitButton.setOnAction(e -> splitAudio());
        merge.setOnAction(e -> mergeAudio());
        effects.getApplyButton().setOnAction(e -> applyEffects());
        stage.setTitle("WaveLab");
        stage.setScene(new Scene(root, 1100, 650));
        stage.show();
    }

    private TextField makeField(String hint) {
        TextField field = new TextField();
        field.setPromptText(hint);
        field.setPrefWidth(85);
        return field;
    }

    private void setAudioControls(boolean enabled) {
        export.setDisable(!enabled);
        save.setDisable(!enabled);
        editBar.setDisable(!enabled);
        zoomIn.setDisable(!enabled);
        zoomOut.setDisable(!enabled);
        effects.getApplyButton().setDisable(!enabled);
    }

    private File chooseFile(String title, String type, boolean saveFile) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(type + " files", "*." + type.toLowerCase()));
        if (saveFile)
            return chooser.showSaveDialog(stage);
        return chooser.showOpenDialog(stage);
    }

    private void importAudio() {
        File file = chooseFile("Import Audio", "WAV", false);
        if (file == null)
            return;
        try {
            AudioBuffer buffer = new AudioImporter().importAudio(file.getAbsolutePath());
            project = new AudioProject(new AudioFile(file.getName(), file.getAbsolutePath()), buffer);
            history.clear();
            remainder = null;
            effects.setEffects(new ArrayList<AudioEffect>());
            showAudio();
            message.setText("Loaded: " + file.getName());
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }

    private void openProject() {
        File file = chooseFile("Open Project", "WPROJ", false);
        if (file == null)
            return;
        try {
            project = manager.openProject(file.getAbsolutePath());
            effects.setEffects(project.getEffects());
            history.clear();
            remainder = null;
            showAudio();
            message.setText("Project opened.");
        } catch (IOException | IllegalArgumentException e) {
            message.setText("Could not open project: " + e.getMessage());
        }
    }

    private void saveProject() {
        if (project == null)
            return;
        try {
            manager.saveProject(project);
            message.setText("Project saved.");
        } catch (IOException e) {
            message.setText("Could not save project: " + e.getMessage());
        }
    }

    private void exportAudio() {
        if (project == null)
            return;
        File file = chooseFile("Export Audio", "WAV", true);
        if (file == null)
            return;
        String path = file.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".wav"))
            path += ".wav";
        try {
            new AudioExporter().exportAudio(project.getProcessed(), path);
            message.setText("Exported: " + path);
        } catch (IOException e) {
            message.setText("Export failed: " + e.getMessage());
        }
    }

    private void applyEffects() {
        if (project == null)
            return;
        saveHistory();
        try {
            project.reset();
            List<AudioEffect> list = effects.getEffects();
            for (int i = 0; i < list.size(); i++)
                project.applyEffect(list.get(i));
            showAudio();
            message.setText("Effects applied.");
        } catch (IllegalArgumentException e) {
            undo();
            message.setText("Effect failed: " + e.getMessage());
        }
    }

    private void trimAudio() {
        if (project == null)
            return;
        AudioBuffer original = project.getOriginal();
        try {
            int first = getFrames(start, original);
            int last = getFrames(end, original);
            AudioBuffer trimmed = editor.trim(original, first, last);
            saveHistory();
            remainder = null;
            replaceOriginal(trimmed);
            message.setText("Audio trimmed.");
        } catch (NumberFormatException e) {
            message.setText("Enter valid times.");
        } catch (IllegalArgumentException e) {
            message.setText("Invalid trim range. Duration: " + getDuration(original));
        }
    }

    private void splitAudio() {
        if (project == null)
            return;
        AudioBuffer original = project.getOriginal();
        try {
            int position = getFrames(split, original);
            if (position <= 0 || position >= original.getLength()) {
                message.setText("Invalid split time. Duration: " + getDuration(original));
                return;
            }
            AudioBuffer[] parts = editor.split(original, position);
            ButtonType first = new ButtonType("First part");
            ButtonType second = new ButtonType("Second part");
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setHeaderText("Which part do you want to keep?");
            alert.getButtonTypes().setAll(first, second, ButtonType.CANCEL);
            alert.showAndWait();
            ButtonType choice = alert.getResult();
            if (choice == null || choice == ButtonType.CANCEL)
                return;
            saveHistory();
            if (choice == first) {
                remainder = parts[1];
                remainderAfter = true;
                replaceOriginal(parts[0]);
            } else {
                remainder = parts[0];
                remainderAfter = false;
                replaceOriginal(parts[1]);
            }
            message.setText("Split complete. Other part is ready to merge.");
        } catch (NumberFormatException e) {
            message.setText("Enter a valid split time.");
        } catch (IllegalArgumentException e) {
            message.setText("Invalid split time. Duration: " + getDuration(original));
        }
    }

    private void mergeAudio() {
        if (project == null)
            return;
        try {
            AudioBuffer first = project.getOriginal();
            AudioBuffer second;
            if (remainder != null) {
                second = remainder;
                if (!remainderAfter) {
                    second = first;
                    first = remainder;
                }
            } else {
                File file = chooseFile("Merge Audio", "WAV", false);
                if (file == null)
                    return;
                second = new AudioImporter().importAudio(file.getAbsolutePath());
            }
            AudioBuffer merged = editor.merge(first, second);
            saveHistory();
            remainder = null;
            replaceOriginal(merged);
            message.setText("Audio merged.");
        } catch (IllegalArgumentException e) {
            message.setText("Merge failed: " + e.getMessage());
        }
    }

    private void replaceOriginal(AudioBuffer buffer) {
        List<AudioEffect> list = project.getEffects();
        project = new AudioProject(project.getFile(), buffer);
        for (int i = 0; i < list.size(); i++)
            project.applyEffect(list.get(i));
        showAudio();
    }

    private void saveHistory() {
        history.add(new Snapshot(copyProject(), remainder, remainderAfter, effects.getEffects()));
        undo.setDisable(false);
    }

    private AudioProject copyProject() {
        AudioProject copy = new AudioProject(project.getFile(), project.getOriginal());
        List<AudioEffect> list = project.getEffects();
        for (int i = 0; i < list.size(); i++)
            copy.applyEffect(list.get(i));
        return copy;
    }

    private void undo() {
        if (history.size() == 0)
            return;
        Snapshot old = history.remove(history.size() - 1);
        project = old.project;
        remainder = old.remainder;
        remainderAfter = old.remainderAfter;
        effects.setEffects(old.effects);
        undo.setDisable(history.size() == 0);
        showAudio();
        message.setText("Undo successful.");
    }

    private int getFrames(TextField field, AudioBuffer buffer) {
        double seconds = Double.parseDouble(field.getText());
        double total = (double) buffer.getLength() / buffer.getSampleRate();
        if (seconds < 0 || seconds > total)
            throw new IllegalArgumentException();
        return (int) (seconds * buffer.getSampleRate());
    }

    private String getDuration(AudioBuffer buffer) {
        double seconds = (double) buffer.getLength() / buffer.getSampleRate();
        return Math.round(seconds * 100) / 100.0 + " seconds";
    }

    private void showAudio() {
        AudioBuffer buffer = project.getProcessed();
        player.load(buffer);
        playback.updateDuration();
        if (waveform != null)
            center.getChildren().remove(waveform);
        waveform = new WaveformView(buffer);
        waveform.drawWaveform();
        center.getChildren().add(waveform);
        zoom = 1;
        setAudioControls(true);
        undo.setDisable(history.size() == 0);
    }

    private void zoomIn() {
        int next = zoom * 2;
        if (project.getProcessed().getLength() / next < 800) {
            message.setText("Cannot zoom further.");
            return;
        }
        zoom = next;
        waveform.setZoomLevel(zoom);
    }

    private void zoomOut() {
        if (zoom > 1) {
            zoom = zoom / 2;
            waveform.setZoomLevel(zoom);
        }
    }

    private class Snapshot {
        AudioProject project;
        AudioBuffer remainder;
        boolean remainderAfter;
        List<AudioEffect> effects;

        Snapshot(AudioProject project, AudioBuffer remainder, boolean after, List<AudioEffect> effects) {
            this.project = project;
            this.remainder = (remainder == null) ? null : remainder.copy();
            this.remainderAfter = after;
            this.effects = new ArrayList<AudioEffect>(effects);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}