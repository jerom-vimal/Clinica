package com.mycompany.clinica;

import java.io.IOException;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AddAnimalController {

    @FXML
    private TextField nombreField;

    @FXML
    private TextField especieField;

    @FXML
    private TextField razaField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button saveButton;

    private final GestorClinica gestorClinica = new GestorClinica();

    @FXML
    public void initialize() {
        if (GestorClinica.getUsuarioConectado() == null) {
            statusLabel.setText("No hay un usuario conectado.");
            saveButton.setDisable(true);
        }
    }

    @FXML
    private void handleSave() throws IOException {
        Usuario usuario = GestorClinica.getUsuarioConectado();
        if (usuario == null) {
            statusLabel.setText("No hay un usuario conectado.");
            return;
        }

        String nombre = nombreField.getText().trim();
        String especie = especieField.getText().trim();
        String raza = razaField.getText().trim();

        if (nombre.isEmpty() || especie.isEmpty()) {
            statusLabel.setText("El nombre y la especie son obligatorios.");
            return;
        }

        try {
            gestorClinica.agregarAnimal(nombre, especie, raza, usuario.getId_usuario());
            App.setRoot("secondary");
        } catch (SQLException ex) {
            System.err.println("No se pudo agregar el animal: " + ex.getMessage());
            statusLabel.setText("No se pudo guardar el animal. Comprueba los datos e inténtalo de nuevo.");
        }
    }

    @FXML
    private void returnToDashboard() throws IOException {
        App.setRoot("secondary");
    }
}
