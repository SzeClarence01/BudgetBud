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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.converter.DoubleStringConverter;

import java.io.*;
import java.net.URL;
import java.util.ResourceBundle;
import com.example.budgetbud.Session;

public class HistoryController implements Initializable {

    private Stage stage;
    private Scene scene;

    @FXML private TableView<Expense> expenseTable;
    @FXML private TableColumn<Expense, String> dateColumn;
    @FXML private TableColumn<Expense, String> categoryColumn;
    @FXML private TableColumn<Expense, String> descriptionColumn;
    @FXML private TableColumn<Expense, Double> amountColumn;
    @FXML private TableColumn<Expense, Void> actionsColumn;

    private final ObservableList<Expense> expenses = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        expenseTable.setEditable(true);
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        dateColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        categoryColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        descriptionColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        amountColumn.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        dateColumn.setOnEditCommit(event -> {
            event.getRowValue().setDate(event.getNewValue());
            saveExpenses();
        });
        categoryColumn.setOnEditCommit(event -> {
            event.getRowValue().setCategory(event.getNewValue());
            saveExpenses();
        });
        descriptionColumn.setOnEditCommit(event -> {
            event.getRowValue().setDescription(event.getNewValue());
            saveExpenses();
        });
        amountColumn.setOnEditCommit(event -> {
            event.getRowValue().setAmount(event.getNewValue());
            saveExpenses();
        });
        loadExpenses();
        addActionButtons();
    }

    private void loadExpenses() {
        expenses.clear();
        String filename = Session.getCurrentUser() + "_expenses.csv";
        File file = new File(filename);

        if (!file.exists()) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Amount,Date,Category,Description");
            } catch (IOException e) {
                System.out.println("Error creating new expense file: " + e.getMessage());
                return;
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean skipHeader = true;
            while ((line = reader.readLine()) != null) {
                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }

                String[] parts = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                if (parts.length >= 4) {
                    double amount;
                    try {
                        amount = Double.parseDouble(parts[0]);
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping invalid amount: " + parts[0]);
                        continue;
                    }

                    String date = parts[1];
                    String category = parts[2].replaceAll("^\"|\"$", "").replace("\"\"", "\"");
                    String description = parts[3].replaceAll("^\"|\"$", "").replace("\"\"", "\"");

                    expenses.add(new Expense(date, category, description, amount));
                }
            }

            expenseTable.setItems(expenses);
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
    }




    private void addActionButtons() {
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox container = new HBox(5, editButton, deleteButton);

            {
                deleteButton.setOnAction(e -> {
                    Expense expense = getTableView().getItems().get(getIndex());
                    expenses.remove(expense);
                    saveExpenses();
                });

                editButton.setOnAction(e -> {
                    Expense expense = getTableView().getItems().get(getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("edit_expense_dialog.fxml"));
                        Parent root = loader.load();

                        EditExpenseDialogController controller = loader.getController();
                        Stage dialogStage = new Stage();
                        controller.setDialogStage(dialogStage);
                        controller.setExpense(expense);

                        dialogStage.setTitle("Edit Expense");
                        dialogStage.setScene(new Scene(root));
                        dialogStage.showAndWait();

                        saveExpenses();
                        expenseTable.refresh();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                });

            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });
    }

    private void saveExpenses() {
        String filename = Session.getCurrentUser() + "_expenses.csv";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Amount,Date,Category,Description");

            for (Expense e : expenses) {
                String category = "\"" + e.getCategory().replace("\"", "\"\"") + "\"";
                String description = "\"" + e.getDescription().replace("\"", "\"\"") + "\"";
                writer.printf("%.2f,%s,%s,%s%n", e.getAmount(), e.getDate(), category, description);
            }
        } catch (IOException e) {
            System.out.println("Error saving expenses: " + e.getMessage());
        }
    }


    @FXML private void switchToDashboard(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("dashboard_view.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("BudgetBud - Dashboard");
        stage.show();
    }

    @FXML private void switchToAddExpense(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("add_expense_view.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("BudgetBud - Add Expense");
        stage.show();
    }

    @FXML private void switchToAnalytics(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("analytics_view.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("BudgetBud - Analytics");
        stage.show();
    }

    @FXML private void logout(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("login_view.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("BudgetBud - Login");
        stage.show();
    }
}
