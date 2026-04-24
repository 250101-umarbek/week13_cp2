package com.example.week13_cp2;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private TextField inputField = new TextField();
    private Label timerLabel = new Label("00:00");
    private Label errorLabel = new Label();
    private Timeline timeline;
    private FadeTransition fade;
    private int remainingSeconds = 0;

    @Override
    public void start(Stage stage) {
        timerLabel.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-font-family: 'monospace';");
        inputField.setPromptText("Minutes");
        inputField.setMaxWidth(100);

        Button startBtn = new Button("Start");
        Button pauseBtn = new Button("Pause/Resume");
        Button resetBtn = new Button("Reset");

        startBtn.setOnAction(e -> startTimer());
        pauseBtn.setOnAction(e -> togglePause());
        resetBtn.setOnAction(e -> resetTimer());

        HBox controls = new HBox(10, startBtn, pauseBtn, resetBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, inputField, timerLabel, controls, errorLabel);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 30;");

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateTimer()));
        timeline.setCycleCount(Timeline.INDEFINITE);

        fade = new FadeTransition(Duration.seconds(0.5), timerLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);

        stage.setTitle("Countdown Timer");
        stage.setScene(new Scene(root, 340, 260));
        stage.show();
    }

    private void startTimer() {
        try {
            int minutes = Integer.parseInt(inputField.getText().trim());
            if (minutes <= 0) throw new NumberFormatException();

            remainingSeconds = minutes * 60;
            errorLabel.setText("");
            timerLabel.setTextFill(Color.BLACK);
            fade.stop();
            timerLabel.setOpacity(1.0);

            updateDisplay();
            timeline.play();
        } catch (NumberFormatException ex) {
            errorLabel.setText("Invalid Input!");
            errorLabel.setTextFill(Color.RED);
        }
    }

    private void updateTimer() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            updateDisplay();
        } else {
            timeline.stop();
            timerLabel.setTextFill(Color.RED);
            fade.play();
        }
    }

    private void updateDisplay() {
        int m = remainingSeconds / 60;
        int s = remainingSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", m, s));
    }

    private void togglePause() {
        if (timeline.getStatus() == Animation.Status.RUNNING) {
            timeline.pause();
        } else if (timeline.getStatus() == Animation.Status.PAUSED) {
            timeline.play();
        }
    }

    private void resetTimer() {
        timeline.stop();
        fade.stop();
        timerLabel.setOpacity(1.0);
        remainingSeconds = 0;
        timerLabel.setText("00:00");
        timerLabel.setTextFill(Color.BLACK);
        errorLabel.setText("");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
