package com.mycompany.clinica;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class PrimaryController {
    
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private GestorClinica gestor = new GestorClinica();

    @FXML
    private void handleLogin() throws IOException {
        String email = emailField.getText();
        String password = passwordField.getText();

        Usuario user = gestor.autenticar(email, password);

        if (user != null) {
            GestorClinica.setUsuarioConectado(user);
            if ("cliente".equalsIgnoreCase(user.getRol())) {
                App.setRoot("secondary");
            }
            else if ("veterinario".equalsIgnoreCase(user.getRol())) {
                App.setRoot("veterinario");
            }

        } else {
            errorLabel.setText("Email ou mot de passe incorrect.");
        }
    }
}
