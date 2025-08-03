module com.example.budgetbud {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;

    opens com.example.budgetbud to javafx.fxml;
    exports com.example.budgetbud;
}