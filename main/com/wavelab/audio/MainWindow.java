
package com.wavelab.audio;

import java.io.*;
import java.util.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

public class MainWindow extends Application {
    private Stage stage;
    private AudioProject project;
    private final AudioEditor editor = new AudioEditor();
    private final ProjectManager manager = new ProjectManager();
    private AudioPlayer player;
    private PlaybackPanel playback;
    private EffectsPanel effects;
    private WaveformView waveform;
    private VBox center;
    private HBox editBar;
    private Label message, info;
    private Button export, save, undo, zoomIn, zoomOut;
    private TextField start, end, split;
    private AudioBuffer remainder;
    private boolean remainderAfter, hasEdits;
    private int zoom = 1;
    private final Deque<Snapshot> history = new ArrayDeque<>();

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        player = new AudioPlayer();
        playback = new PlaybackPanel(player);
        effects = new EffectsPanel();

        message = new Label("Import an audio file to get started.");
        info = new Label("");

        Button load = new Button("Import");
        Button open = new Button("Open Project");
        export = new Button("Export");
        save = new Button("Save Project");
        undo = new Button("Undo");
        zoomIn = new Button("Zoom +");
        zoomOut = new Button("Zoom -");

        start = field("Start (s)");
        end = field("End (s)");
        split = field("Split at (s)");

        Button trim = new Button("Trim");
        Button divide = new Button("Split");
        Button merge = new Button("Merge");

        HBox toolbar = new HBox(8, load, open, export, save, undo, zoomIn, zoomOut);
        editBar = new HBox(8, start, end, trim, split, divide, merge);

        center = new VBox(12, new Label("WaveLab Audio Editor"),
                message, toolbar, editBar, info);
        center.setPadding(new Insets(15));
        playback.setPadding(new Insets(10));

        export.setDisable(true);
        save.setDisable(true);
        undo.setDisable(true);
        editBar.setDisable(true);
        setDisabled(true);

        load.setOnAction(e -> importAudio());
        open.setOnAction(e -> openProject());
        export.setOnAction(e -> exportAudio());
        save.setOnAction(e -> saveProject());
        undo.setOnAction(e -> undo());
        zoomIn.setOnAction(e -> zoomIn());
        zoomOut.setOnAction(e -> zoomOut());
        trim.setOnAction(e -> trimAudio());
        divide.setOnAction(e -> splitAudio());
        merge.setOnAction(e -> mergeAudio());
        effects.getApplyButton().setOnAction(e -> applyEffects());

        BorderPane root = new BorderPane();
        root.setCenter(center);
        root.setRight(effects);
        root.setBottom(playback);

        stage.setTitle("WaveLab");
        stage.setScene(new Scene(root, 1100, 650));
        stage.show();
    }

    private TextField field(String hint) {
        TextField f = new TextField();
        f.setPromptText(hint);
        f.setPrefWidth(85);
        return f;
    }

    private void setDisabled(boolean value) {
        zoomIn.setDisable(value);
        zoomOut.setDisable(value);
        effects.getApplyButton().setDisable(value);
    }

    private File choose(String title, boolean saving, String type) {
        FileChooser c = new FileChooser();
        c.setTitle(title);
        c.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(type, "*." + type.toLowerCase()));
        return saving ? c.showSaveDialog(stage) : c.showOpenDialog(stage);
    }

    private void importAudio() {
        File f = choose("Import Audio", false, "WAV");
        if (f == null) return;
        try {
            AudioBuffer b = new AudioImporter().importAudio(f.getAbsolutePath());
            project = new AudioProject(new AudioFile(f.getName(), f.getAbsolutePath()), b);
            history.clear();
            remainder = null;
            hasEdits = false;
            effects.setEffects(Collections.emptyList());
            showAudio();
            message.setText("Loaded: " + f.getName());
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }

    private void openProject() {
        File f = choose("Open Project", false, "WPROJ");
        if (f == null) return;
        try {
            project = manager.openProject(f.getAbsolutePath());
            effects.setEffects(project.getEffects());
            history.clear();
            remainder = null;
            hasEdits = false;
            showAudio();
            message.setText("Project opened.");
        } catch (Exception e) {
            message.setText("Could not open project: " + e.getMessage());
        }
    }

    private void saveProject() {
        if (project == null) return;
        try {
            manager.saveProject(project);
            message.setText("Project saved. Export WAV to preserve audio edits.");
        } catch (IOException e) {
            message.setText("Could not save project.");
        }
    }

    private void exportAudio() {
        if (project == null) return;
        File f = choose("Export Audio", true, "WAV");
        if (f == null) return;
        String path = f.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".wav")) path += ".wav";
        try {
            new AudioExporter().exportAudio(project.getProcessed(), path);
            message.setText("Exported: " + path);
        } catch (IOException e) {
            message.setText("Export failed.");
        }
    }

    private void applyEffects() {
        if (project == null) return;
        saveHistory();
        try {
            project.reset();
            for (AudioEffect e : effects.getEffects()) project.applyEffect(e);
            showAudio();
            message.setText("Effects applied.");
        } catch (IllegalArgumentException e) {
            undo();
            message.setText("Effect failed: " + e.getMessage());
        }
    }

    private void trimAudio() {
        if (project == null) return;
        AudioBuffer b = project.getOriginal();
        try {
            AudioBuffer result = editor.trim(b, frames(start, b), frames(end, b));
            saveHistory();
            remainder = null;
            replaceOriginal(result);
            message.setText("Audio trimmed.");
        } catch (NumberFormatException e) {
            message.setText("Enter valid times.");
        } catch (IllegalArgumentException e) {
            message.setText("Invalid trim range. Duration: " + duration(b));
        }
    }

    private void splitAudio() {
        if (project == null) return;
        AudioBuffer b = project.getOriginal();
        try {
            int position = frames(split, b);
            if (position <= 0 || position >= b.getLength())
                throw new IllegalArgumentException();

            AudioBuffer[] parts = editor.split(b, position);
            ButtonType first = new ButtonType("First part");
            ButtonType second = new ButtonType("Second part");
            Alert a = new Alert(Alert.AlertType.CONFIRMATION);
            a.setHeaderText("Which part do you want to keep?");
            a.getButtonTypes().setAll(first, second, ButtonType.CANCEL);
            Optional<ButtonType> choice = a.showAndWait();

            if (!choice.isPresent() || choice.get() == ButtonType.CANCEL) return;

            saveHistory();
            remainderAfter = choice.get() == first;
            remainder = parts[remainderAfter ? 1 : 0];
            replaceOriginal(parts[remainderAfter ? 0 : 1]);
            message.setText("Split complete. Other part ready to merge.");
        } catch (NumberFormatException e) {
            message.setText("Enter a valid split time.");
        } catch (IllegalArgumentException e) {
            message.setText("Invalid split time. Duration: " + duration(b));
        }
    }

    private void mergeAudio() {
        if (project == null) return;
        try {
            AudioBuffer result;
            if (remainder != null) {
                result = remainderAfter
                        ? editor.merge(project.getOriginal(), remainder)
                        : editor.merge(remainder, project.getOriginal());
            } else {
                File f = choose("Merge Audio", false, "WAV");
                if (f == null) return;
                AudioBuffer other = new AudioImporter().importAudio(f.getAbsolutePath());
                result = editor.merge(project.getOriginal(), other);
            }
            saveHistory();
            remainder = null;
            replaceOriginal(result);
            message.setText("Audio merged.");
        } catch (IllegalArgumentException e) {
            message.setText("Merge failed: " + e.getMessage());
        }
    }

    private void replaceOriginal(AudioBuffer b) {
        List<AudioEffect> applied = project.getEffects();
        project = new AudioProject(project.getFile(), b);
        for (AudioEffect e : applied) project.applyEffect(e);
        hasEdits = true;
        showAudio();
    }

    private void saveHistory() {
        history.push(new Snapshot(copyProject(), remainder, remainderAfter,
                hasEdits, effects.getEffects()));
        undo.setDisable(false);
    }

    private AudioProject copyProject() {
        AudioProject copy = new AudioProject(project.getFile(), project.getOriginal());
        for (AudioEffect e : project.getEffects()) copy.applyEffect(e);
        return copy;
    }

    private void undo() {
        if (history.isEmpty()) return;
        Snapshot s = history.pop();
        project = s.project;
        remainder = s.remainder;
        remainderAfter = s.remainderAfter;
        hasEdits = s.hasEdits;
        effects.setEffects(s.effects);
        undo.setDisable(history.isEmpty());
        showAudio();
        message.setText("Undo successful.");
    }

    private int frames(TextField field, AudioBuffer b) {
        double seconds = Double.parseDouble(field.getText().trim());
        double total = (double) b.getLength() / b.getSampleRate();
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > total)
            throw new IllegalArgumentException();
        return (int) Math.round(seconds * b.getSampleRate());
    }

    private String duration(AudioBuffer b) {
        return String.format("%.2f seconds",
                (double) b.getLength() / b.getSampleRate());
    }

    private void showAudio() {
        AudioBuffer b = project.getProcessed();
        player.load(b);
        playback.updateDuration();
        center.getChildren().remove(waveform);
        waveform = new WaveformView(b);
        waveform.drawWaveform();
        center.getChildren().add(waveform);
        zoom = 1;
        export.setDisable(false);
        save.setDisable(false);
        setDisabled(false);
        editBar.setDisable(false);
        showReport();
    }

    private void showReport() {
        AudioBuffer b = project.getProcessed();
        QualityInspector q = new QualityInspector(b);
        AudioComparison c = new AudioComparison(project.getOriginal(), b);
        info.setText(String.format(
                "Peak: %.2f | Clipped: %.2f%% | Clipping: %s | Silent: %s\n"
                        + "Original/current peak: %.2f / %.2f | Difference: %.4f",
                q.getPeak(), q.getClippedPercentage(), q.isClipping(), q.isSilent(),
                c.getPeakOriginal(), c.getPeakProcessed(), c.getAverageDifference()));
    }

    private void zoomIn() {
        int next = zoom * 2;
        if (project.getProcessed().getLength() / next < 800) {
            message.setText("Cannot zoom further.");
            return;
        }
        waveform.setZoomLevel(zoom = next);
    }

    private void zoomOut() {
        if (zoom > 1) waveform.setZoomLevel(zoom /= 2);
    }

    private static class Snapshot {
        AudioProject project;
        AudioBuffer remainder;
        boolean remainderAfter, hasEdits;
        List<AudioEffect> effects;

        Snapshot(AudioProject p, AudioBuffer r, boolean after,
                 boolean edited, List<AudioEffect> effects) {
            project = p;
            remainder = r == null ? null : r.copy();
            remainderAfter = after;
            hasEdits = edited;
            this.effects = new ArrayList<>(effects);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
