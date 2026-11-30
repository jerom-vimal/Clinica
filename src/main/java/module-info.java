module com.mycompany.clinica {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.mycompany.clinica to javafx.fxml;
    exports com.mycompany.clinica;
}
