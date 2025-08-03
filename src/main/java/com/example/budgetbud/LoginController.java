package com.example.budgetbud;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;

import java.io.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label loginStatus;

    private static final String USERS_FILE = "users.csv";

    // ✅ Store the current logged-in username
    private static String currentUsername;

    public static String getCurrentUsername() {
        return currentUsername;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String enteredUsername = usernameField.getText();
        String enteredPassword = passwordField.getText();

        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                String storedUsername = parts[0];
                String storedPassword = parts[1];

                if (storedUsername.equals(enteredUsername) && storedPassword.equals(enteredPassword)) {
                    // ✅ Set the current user
                    currentUsername = enteredUsername;
                    Session.setCurrentUser(enteredUsername);

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/budgetbud/dashboard_view.fxml"));
                    Scene scene = new Scene(loader.load());
                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("Dashboard");
                    stage.show();
                    return;
                }
            }
            loginStatus.setText("Invalid username or password.");
        } catch (IOException e) {
            loginStatus.setText("Login failed. File error.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String newUsername = usernameField.getText();
        String newPassword = passwordField.getText();

        if (newUsername.isBlank() || newPassword.isBlank()) {
            loginStatus.setText("Please enter username and password.");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            writer.newLine();
            writer.write(newUsername + "," + newPassword);

            // ✅ Create user-specific files on registration
            String budgetFile = newUsername + "_budget.csv";
            String expensesFile = newUsername + "_expenses.csv";
            String settingsFile = newUsername + "_settings.properties";

            // Budget
            File bFile = new File(budgetFile);
            if (!bFile.exists()) {
                try (FileWriter bw = new FileWriter(budgetFile)) {
                    bw.write("0.0");  // Initial budget
                }
            }

            // Expenses
            File eFile = new File(expensesFile);
            if (!eFile.exists()) {
                try (FileWriter ew = new FileWriter(expensesFile)) {
                    ew.write("Amount,Date,Category,Description\n");  // Header
                }
            }

            // Settings
            File sFile = new File(settingsFile);
            if (!sFile.exists()) {
                try (FileWriter sw = new FileWriter(sFile)) {
                    sw.write("autoReset=false\nnotifications=false\n");
                }
            }

            loginStatus.setText("Registration successful.");
        } catch (IOException e) {
            loginStatus.setText("Registration failed.");
            e.printStackTrace();
        }
    }
}
