package com.example.week13_cp2;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ContactBook extends Application {

    private Stage primaryStage;
    private ListView<String> listView = new ListView<>();
    private Label errorLabel = new Label();

    private TextField nameField = new TextField();
    private TextField phoneField = new TextField();
    private TextField emailField = new TextField();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showContactListScene();
        stage.setTitle("Contact Book");
        stage.show();
    }

    private void showContactListScene() {
        loadContacts();
        Button addBtn = new Button("Add New");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> showAddContactScene());
        deleteBtn.setOnAction(e -> deleteSelected());
        refreshBtn.setOnAction(e -> loadContacts());

        VBox root = new VBox(10, listView, new HBox(10, addBtn, deleteBtn, refreshBtn), errorLabel);
        root.setPadding(new Insets(20));
        primaryStage.setScene(new Scene(root, 480, 380));
    }

    private void showAddContactScene() {
        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10);
        grid.add(new Label("Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1); grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2); grid.add(emailField, 1, 2);

        Button saveBtn = new Button("Save");
        Button cancelBtn = new Button("Cancel");

        saveBtn.setOnAction(e -> saveContact());
        cancelBtn.setOnAction(e -> showContactListScene());

        VBox root = new VBox(10, grid, new HBox(10, saveBtn, cancelBtn), errorLabel);
        root.setPadding(new Insets(20));
        primaryStage.setScene(new Scene(root, 480, 380));
    }

    private void loadContacts() {
        ObservableList<String> items = FXCollections.observableArrayList();
        try (BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 3) items.add(p[0] + " --- " + p[1] + "@" + p[2]);
            }
        } catch (IOException e) { /* File might not exist yet */ }
        listView.setItems(items);
    }

    private void saveContact() {
        if (nameField.getText().isEmpty() || phoneField.getText().isEmpty() || emailField.getText().isEmpty()) {
            errorLabel.setText("All fields required!");
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt", true))) {
            bw.write(nameField.getText() + "|" + phoneField.getText() + "|" + emailField.getText());
            bw.newLine();
            nameField.clear(); phoneField.clear(); emailField.clear();
            showContactListScene();
        } catch (IOException e) { errorLabel.setText("Error saving file."); }
    }

    private void deleteSelected() {
        String selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        List<String> remaining = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("contacts.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (!(p[0] + " --- " + p[1] + "@" + p[2]).equals(selected)) remaining.add(line);
            }
        } catch (IOException e) { return; }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("contacts.txt"))) {
            for (String s : remaining) { bw.write(s); bw.newLine(); }
        } catch (IOException e) { errorLabel.setText("Error deleting."); }
        loadContacts();
    }

    public static void main(String[] args) { launch(args); }
}