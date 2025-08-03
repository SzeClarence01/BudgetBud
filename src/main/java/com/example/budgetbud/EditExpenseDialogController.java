package com.example.budgetbud;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditExpenseDialogController {

    @FXML private TextField dateField;
    @FXML private TextField categoryField;
    @FXML private TextField descriptionField;
    @FXML private TextField amountField;

    private Expense expense;
    private Stage dialogStage;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setExpense(Expense expense) {
        this.expense = expense;

        dateField.setText(expense.getDate());
        categoryField.setText(expense.getCategory());
        descriptionField.setText(expense.getDescription());
        amountField.setText(String.valueOf(expense.getAmount()));
    }

    @FXML
    private void onSave() {
        expense.setDate(dateField.getText());
        expense.setCategory(categoryField.getText());
        expense.setDescription(descriptionField.getText());

        try {
            double parsedAmount = Double.parseDouble(amountField.getText());
            expense.setAmount(parsedAmount);
        } catch (NumberFormatException e) {
            expense.setAmount(0);
        }

        dialogStage.close();
    }

    @FXML
    private void onCancel() {
        dialogStage.close();
    }
}
