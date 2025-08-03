package com.example.budgetbud;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class DashboardController {

    private Stage stage;
    private Scene scene;

    @FXML private Label totalExpensesLabel;
    @FXML private Label avgExpenseLabel;
    @FXML private Label transactionCountLabel;
    @FXML private Label remainingBudgetLabel;
    @FXML private ProgressBar budgetProgressBar;
    @FXML private ListView<String> recentExpensesList;

    @FXML
    public void initialize() {
        String username = Session.getCurrentUser();
        if (username == null || username.isBlank()) {
            System.out.println("No logged in user — using default filenames.");
            username = "default";
        }

        String expensesFile = username + "_expenses.csv";
        String budgetFile = username + "_budget.csv";

        double budget = loadBudget(budgetFile);
        double totalExpenses = 0;
        int count = 0;

        List<String> recent = new LinkedList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(expensesFile))) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine && line.toLowerCase().contains("amount")) {
                    isFirstLine = false;
                    continue;
                }

                String[] data = line.split(",");
                if (data.length >= 4) {
                    try {
                        double amount = Double.parseDouble(data[0]);
                        totalExpenses += amount;
                        count++;
                        String display = String.format("₱%s - %s: %s (%s)",
                                data[0], data[1], data[2], data[3]);
                        recent.add(display);
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping invalid amount: " + data[3]);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading " + expensesFile + ": " + e.getMessage());
        }

        double avg = (count > 0) ? totalExpenses / count : 0;
        double remaining = budget - totalExpenses;
        double progress = (budget > 0) ? totalExpenses / budget : 0;

        totalExpensesLabel.setText(String.format("₱%,.2f", totalExpenses));
        avgExpenseLabel.setText(String.format("₱%,.2f", avg));
        transactionCountLabel.setText(String.valueOf(count));
        remainingBudgetLabel.setText(String.format("₱%,.2f", remaining));
        budgetProgressBar.setProgress(Math.min(progress, 1.0));

        Collections.reverse(recent);
        ObservableList<String> recentDisplay = FXCollections.observableArrayList(
                recent.subList(0, Math.min(5, recent.size()))
        );
        recentExpensesList.setItems(recentDisplay);
    }

    private double loadBudget(String budgetFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(budgetFile))) {
            String line = reader.readLine();
            if (line != null) {
                return Double.parseDouble(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading budget: " + e.getMessage());
        }
        return 0.0;
    }

    @FXML
    private void backToDashboard(ActionEvent event) throws IOException {
        loadScene(event, "dashboard_view.fxml", "Dashboard");
    }

    @FXML
    private void goToAddExpense(ActionEvent event) throws IOException {
        loadScene(event, "add_expense_view.fxml", "Expense");
    }

    @FXML
    private void goToHistory(ActionEvent event) throws IOException {
        loadScene(event, "history_view.fxml", "History");
    }

    @FXML
    private void goToAnalytics(ActionEvent event) throws IOException {
        loadScene(event, "analytics_view.fxml", "Analytics");
    }

    @FXML
    private void logout(ActionEvent event) throws IOException {
        Session.setCurrentUser(null);
        loadScene(event, "login_view.fxml", "Login");
    }

    private void loadScene(ActionEvent event, String fxmlName, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/budgetbud/" + fxmlName));
        Parent root = loader.load();
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("BudgetBud - " + title);
        stage.show();
    }
}
