package com.example.budgetbud;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class AnalyticsController {
    private Stage stage;
    private Scene scene;

    @FXML private TextField budgetField;
    @FXML private PieChart categoryChart;
    @FXML private CheckBox autoResetCheckbox;
    @FXML private CheckBox notificationsCheckbox;

    @FXML
    private void initialize() {
        loadPieChartData();
        loadSettings();
    }

    private void loadPieChartData() {
        Map<String, Double> categoryTotals = new HashMap<>();
        String currentUser = Session.getCurrentUser();
        File file = new File(currentUser + "_expenses.csv"); // <- fixed

        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine && line.toLowerCase().contains("amount")) {
                    isFirstLine = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String category = parts[2].replaceAll("^\"|\"$", "").replace("\"\"", "\"");
                    double amount = Double.parseDouble(parts[0]);
                    categoryTotals.put(category, categoryTotals.getOrDefault(category, 0.0) + amount);
                }
            }

            ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                chartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }

            categoryChart.setData(chartData);
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading pie chart: " + e.getMessage());
        }
    }

    private void loadSettings() {
        String currentUser = Session.getCurrentUser();
        File settingsFile = new File(currentUser + "_settings.properties"); // <- fixed

        Properties props = new Properties();
        try (FileReader reader = new FileReader(settingsFile)) {
            props.load(reader);
            autoResetCheckbox.setSelected(Boolean.parseBoolean(props.getProperty("autoReset", "false")));
            notificationsCheckbox.setSelected(Boolean.parseBoolean(props.getProperty("notifications", "false")));
        } catch (IOException e) {
            System.out.println("No settings file found for user: " + currentUser);
        }

        // Load and display budget
        File budgetFile = new File(currentUser + "_budget.csv"); // <- fixed
        try (BufferedReader budgetReader = new BufferedReader(new FileReader(budgetFile))) {
            String budgetValue = budgetReader.readLine();
            if (budgetValue != null) {
                budgetField.setText(budgetValue);
            }
        } catch (IOException e) {
            System.out.println("No budget file found for user: " + currentUser);
        }
    }

    private void saveSettings() {
        String currentUser = Session.getCurrentUser();
        File settingsFile = new File(currentUser + "_settings.properties"); // <- fixed

        Properties props = new Properties();
        props.setProperty("autoReset", String.valueOf(autoResetCheckbox.isSelected()));
        props.setProperty("notifications", String.valueOf(notificationsCheckbox.isSelected()));

        try (FileWriter writer = new FileWriter(settingsFile)) {
            props.store(writer, "User Settings");
            System.out.println("Settings saved.");
        } catch (IOException e) {
            System.out.println("Error saving settings: " + e.getMessage());
        }
    }

    @FXML
    private void updateBudget(ActionEvent event) {
        String budgetText = budgetField.getText();
        String currentUser = Session.getCurrentUser();

        try {
            double budget = Double.parseDouble(budgetText);
            try (FileWriter writer = new FileWriter(currentUser + "_budget.csv")) { // <- fixed
                writer.write(String.valueOf(budget));
                System.out.println("Budget saved: " + budget);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid budget input.");
        } catch (IOException e) {
            System.out.println("Error writing budget file: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportCsv(ActionEvent event) {
        String currentUser = Session.getCurrentUser();
        File sourceFile = new File(currentUser + "_expenses.csv"); // <- fixed
        File exportFile = new File("expenses_export.csv");

        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile));
             FileWriter writer = new FileWriter(exportFile)) {

            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line + "\n");
            }

            System.out.println("Expenses exported to " + exportFile.getName());
        } catch (IOException e) {
            System.out.println("Error exporting CSV: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetData(ActionEvent event) {
        String currentUser = Session.getCurrentUser();
        File file = new File(currentUser + "_expenses.csv"); // <- fixed

        try (FileWriter writer = new FileWriter(file, false)) {
            writer.write("Amount,Date,Category,Description\n");
            System.out.println("All expense data has been reset.");
        } catch (IOException e) {
            System.out.println("Error resetting data: " + e.getMessage());
        }

        categoryChart.setData(FXCollections.observableArrayList());
    }

    @FXML
    private void onCheckboxChanged() {
        saveSettings();
    }

    @FXML
    private void switchToDashboard(ActionEvent event) throws IOException {
        switchScene(event, "dashboard_view.fxml", "Dashboard");
    }

    @FXML
    private void switchToAddExpense(ActionEvent event) throws IOException {
        switchScene(event, "add_expense_view.fxml", "Add Expense");
    }

    @FXML
    private void switchToHistory(ActionEvent event) throws IOException {
        switchScene(event, "history_view.fxml", "History");
    }

    @FXML
    private void logout(ActionEvent event) throws IOException {
        switchScene(event, "login_view.fxml", "Login");
    }

    private void switchScene(ActionEvent event, String fxml, String title) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxml));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("BudgetBud - " + title);
        stage.show();
    }
}
