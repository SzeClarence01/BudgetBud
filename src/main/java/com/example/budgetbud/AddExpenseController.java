package com.example.budgetbud;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class AddExpenseController implements Initializable {
    private Stage stage;
    private Scene scene;

    @FXML private ComboBox<String> categoryField;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private TextField descriptionField;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ObservableList<String> categories = FXCollections.observableArrayList(
                "Food", "Transport", "Utilities", "Entertainment", "Healthcare", "Other"
        );
        categoryField.setItems(categories);
    }

    @FXML
    private void handleAddExpense(ActionEvent event) {
        String category = categoryField.getValue();
        String amountText = amountField.getText();
        LocalDate date = datePicker.getValue();
        String description = descriptionField.getText();

        if (category == null || amountText.isBlank() || date == null || description.isBlank()) {
            System.out.println("❌ All fields must be filled.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            System.out.println("❌ Amount must be a valid number.");
            return;
        }

        // ✅ Use per-user expense file
        String currentUser = Session.getCurrentUser();
        File file = new File(currentUser + "_expenses.csv");
        boolean fileExists = file.exists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (!fileExists || file.length() == 0) {
                writer.write("Amount,Date,Category,Description");
                writer.newLine();
            }

            String line = String.format("%.2f,%s,\"%s\",\"%s\"",
                    amount,
                    date.toString(),
                    category.replace("\"", "\"\""),
                    description.replace("\"", "\"\""));

            writer.write(line);
            writer.newLine();

            System.out.println("✅ Expense added.");

            // Clear inputs
            amountField.clear();
            descriptionField.clear();
            categoryField.getSelectionModel().clearSelection();
            datePicker.setValue(null);
        } catch (IOException e) {
            System.out.println("❌ Error saving expense: " + e.getMessage());
        }
    }

    @FXML
    private void switchToDashboard(ActionEvent event) throws IOException {
        switchView(event, "dashboard_view.fxml", "Dashboard");
    }

    @FXML
    private void switchToHistory(ActionEvent event) throws IOException {
        switchView(event, "history_view.fxml", "History");
    }

    @FXML
    private void switchToAnalytics(ActionEvent event) throws IOException {
        switchView(event, "analytics_view.fxml", "Analytics");
    }

    @FXML
    private void logout(ActionEvent event) throws IOException {
        switchView(event, "login_view.fxml", "Login");
    }

    private void switchView(ActionEvent event, String fxmlFile, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }
}
