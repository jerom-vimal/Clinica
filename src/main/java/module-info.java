module com.mycompany.clinica {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.clinica to javafx.fxml;
    exports com.mycompany.clinica;
}
