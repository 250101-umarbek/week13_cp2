package com.example.week13_cp2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    private TextField categoryField = new TextField();
    private TextField amountField = new TextField();
    private TextField noteField = new TextField();
    private Label statusLabel = new Label();
    private TextArea summaryArea = new TextArea();

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Category:"), 0, 0);
        grid.add(categoryField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Note:"), 0, 2);
        grid.add(noteField, 1, 2);

        Button addButton = new Button("Add Expense");
        Button summaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        summaryArea.setEditable(false);

        addButton.setOnAction(e -> handleAddExpense());

        summaryButton.setOnAction(e -> handleShowSummary());

        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        VBox root = new VBox(12, grid, addButton, summaryButton, clearButton, statusLabel, summaryArea);
        root.setPadding(new Insets(20));

        stage.setTitle("Expense Tracker");
        stage.setScene(new Scene(root, 460, 420));
        stage.show();
    }

    private void handleAddExpense() {
        String category = categoryField.getText().trim();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (category.isEmpty() || amountStr.isEmpty()) {
            statusLabel.setText("Error: Category and Amount are required.");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            try (BufferedWriter bw = new BufferedWriter(new FileWriter("expenses.txt", true))) {
                bw.write(category + "|" + amount + "|" + note);
                bw.newLine();
            }

            statusLabel.setText("Saved!");
            statusLabel.setTextFill(Color.GREEN);
        } catch (NumberFormatException | IOException ex) {
            statusLabel.setText("Error: Invalid amount or file issue.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    private void handleShowSummary() {
        double total = 0;
        StringBuilder sb = new StringBuilder();
        File file = new File("expenses.txt");

        if (!file.exists()) {
            summaryArea.setText("No data found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length >= 2) {
                    double amount = Double.parseDouble(p[1]);
                    total += amount;
                    String note = (p.length > 2) ? " (" + p[2] + ")" : "";
                    sb.append(p[0]).append(" --- $").append(String.format("%.2f", amount)).append(note).append("\n");
                }
            }
            sb.append("Total: $").append(String.format("%.2f", total));
            summaryArea.setText(sb.toString());
        } catch (IOException | NumberFormatException ex) {
            summaryArea.setText("Error reading file.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}