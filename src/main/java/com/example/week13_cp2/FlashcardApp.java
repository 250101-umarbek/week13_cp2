package com.example.week13_cp2;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean isShowingAnswer = false;

    private Label cardLabel = new Label();
    private Label indexLabel = new Label();

    @Override
    public void start(Stage stage) {
        loadCards();

        if (cards.isEmpty()) {
            cardLabel.setText("No cards found. Add cards to cards.txt and restart.");
        } else {
            updateCardDisplay();
        }

        cardLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 20;");
        cardLabel.setWrapText(true);
        cardLabel.setAlignment(Pos.CENTER);

        Button flipBtn = new Button("Flip");
        Button prevBtn = new Button("Previous");
        Button nextBtn = new Button("Next");

        flipBtn.setOnAction(e -> toggleSide());
        prevBtn.setOnAction(e -> navigate(-1));
        nextBtn.setOnAction(e -> navigate(1));

        HBox buttonBox = new HBox(10, prevBtn, flipBtn, nextBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, indexLabel, cardLabel, buttonBox);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 30;");

        stage.setTitle("Flashcard Study App");
        stage.setScene(new Scene(root, 480, 300));
        stage.show();
    }

    private void loadCards() {
        try (BufferedReader br = new BufferedReader(new FileReader("cards.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) cards.add(parts);
            }
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }
    }

    private void updateCardDisplay() {
        if (cards.isEmpty()) return;
        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if (!isShowingAnswer) {
            cardLabel.setText(cards.get(currentIndex)[0]);
            cardLabel.setStyle("-fx-background-color: lightblue; -fx-font-size: 20px; -fx-font-weight: bold;");
        } else {
            cardLabel.setText(cards.get(currentIndex)[1]);
            cardLabel.setStyle("-fx-background-color: lightgreen; -fx-font-size: 20px; -fx-font-weight: bold;");
        }
    }

    private void toggleSide() {
        isShowingAnswer = !isShowingAnswer;
        updateCardDisplay();
    }

    private void navigate(int direction) {
        if (cards.isEmpty()) return;
        currentIndex = (currentIndex + direction + cards.size()) % cards.size();
        isShowingAnswer = false;
        updateCardDisplay();
    }

    public static void main(String[] args) {
        launch(args);
    }
}