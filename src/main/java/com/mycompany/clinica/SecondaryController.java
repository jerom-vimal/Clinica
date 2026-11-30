package com.mycompany.clinica;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SecondaryController {

    private static final String DB_URL = "jdbc:sqlite:C:" + "\\Users\\robin\\OneDrive\\Documents\\robin\\5if\\prog_orientada_objeto\\proyecto\\base.db";

    @FXML
    private ComboBox<Animal> animalComboBox;

    @FXML
    private ComboBox<Cita> citaComboBox;

    @FXML
    private ComboBox<Motivo> motivoComboBox;

    @FXML
    private TextField otroField;

    @FXML
    private ComboBox<Usuario> vetoComboBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<String> horaComboBox;

    @FXML
    private Label statusLabel;

    @FXML
    private Button confirmButton;

    @FXML
    private Button logoutButton;

    private GestorClinica gestorClinica = new GestorClinica();
    private Usuario usuarioConectado;

    @FXML
    public void initialize() {
        cargarDatos();
    }

    public void setUsuarioConectado(Usuario usuario) {
        this.usuarioConectado = usuario;
        cargarDatos();
    }

    private void cargarDatos() {
        citaComboBox.getItems().setAll(obtenerCitasEnBase());

        if (usuarioConectado != null) {
            animalComboBox.getItems().setAll(
                gestorClinica.obtenerAnimalesDeUsuario(usuarioConectado.getId_usuario())
            );
        }
    }

    private List<Cita> obtenerCitasEnBase() {
        List<Cita> lista = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery(
                "SELECT id_cita, fecha_hora, status, id_animal, id_veto, id_motivo FROM Cita"
            );
            while (rst.next()) {
                lista.add(new Cita(
                    rst.getInt("id_cita"),
                    rst.getString("fecha_hora"),
                    rst.getString("status"),
                    rst.getInt("id_animal"),
                    rst.getInt("id_veto"),
                    rst.getInt("id_motivo")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    @FXML
    private void handleMotivoChange() {
        if (motivoComboBox == null || otroField == null) {
            return;
        }
        Motivo seleccionado = motivoComboBox.getValue();
        boolean esOtro = seleccionado != null && "Otro".equalsIgnoreCase(seleccionado.getDenominacacion());
        otroField.setVisible(esOtro);
        otroField.setManaged(esOtro);
        if (!esOtro) {
            otroField.clear();
        }
    }

    @FXML
    private void handleConfirmCita() {
        Cita citaSeleccionada = citaComboBox.getValue();
        Animal animalSeleccionado = animalComboBox.getValue();

        if (citaSeleccionada == null || animalSeleccionado == null) {
            statusLabel.setText("Selecciona una cita y un animal.");
            return;
        }

        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            String sql = "UPDATE Cita SET id_animal = " + animalSeleccionado.getId_animal()
                    + " WHERE id_cita = " + citaSeleccionada.getId_cita();
            cmd.executeUpdate(sql);
            cmd.close();
            cnx.close();

            statusLabel.setText("Cita #" + citaSeleccionada.getId_cita() + " asignada a " + animalSeleccionado.getNombre() + ".");
            citaComboBox.getItems().setAll(obtenerCitasEnBase());
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            statusLabel.setText("Error al actualizar la cita.");
        }
    }

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}