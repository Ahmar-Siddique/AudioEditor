
package com.wavelab.audio;

import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.animation.*;
import javafx.util.Duration;

public class PlaybackPanel extends HBox {

    private AudioPlayer player;

    private Button playButton;
    private Button pauseButton;
    private Button stopButton;

    private Slider slider;
    private Label timeLabel;

    private Timeline playbackTimer;

    public PlaybackPanel(AudioPlayer player) {

        super(10);

        if (player == null) {
            throw new IllegalArgumentException("Invalid Input");
        }

        this.player = player;

        playButton = new Button("Play");
        pauseButton = new Button("Pause");
        stopButton = new Button("Stop");

        slider = new Slider(0, 0, 0);
        timeLabel = new Label("00:00");

        slider.setDisable(true);
        playButton.setDisable(true);
        pauseButton.setDisable(true);
        stopButton.setDisable(true);

        super.getChildren().addAll(
                playButton,
                pauseButton,
                stopButton,
                slider,
                timeLabel
        );

        playButton.setOnAction(event -> {
            player.play();
        });

        pauseButton.setOnAction(event -> {
            player.pause();
        });

        stopButton.setOnAction(event -> {
            player.stop();
            slider.setValue(0);
            updateTimeLabel();
        });

        slider.setOnMouseReleased(event -> {
            int value = (int) slider.getValue();

            player.setPosition(value);
            updateTimeLabel();
        });

        playbackTimer = new Timeline(
                new KeyFrame(Duration.millis(100), event -> {

                    if (player.isPlaying()) {
                        slider.setValue(player.getCurrentFrame());
                        updateTimeLabel();
                    }

                })
        );

        playbackTimer.setCycleCount(Timeline.INDEFINITE);
        playbackTimer.play();
    }

    public void updateDuration() {

        slider.setMax(player.getFrames());

        slider.setDisable(false);
        playButton.setDisable(false);
        pauseButton.setDisable(false);
        stopButton.setDisable(false);
    }

    public void updateTimeLabel() {

        double totalSec =
                slider.getValue() / player.getSampleRate();

        int min = (int) totalSec / 60;
        int sec = (int) totalSec % 60;

        timeLabel.setText(
                String.format("%02d:%02d", min, sec)
        );
    }
}
