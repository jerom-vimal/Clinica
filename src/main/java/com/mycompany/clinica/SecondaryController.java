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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SecondaryController {

    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\jerom\\OneDrive\\Documents\\INSA_COUR\\4IF\\Mexico\\POM\\Proyecto\\Clinica\\base.db";

    @FXML
    private ComboBox<Animal> animalComboBox;

    @FXML
    private ComboBox<Motivo> motivoComboBox;

    @FXML
    private TextField otroField;

    @FXML
    private ComboBox<Cita> citaComboBox;

    @FXML
    private Label statusLabel;

    @FXML
    private Button confirmButton;

    @FXML
    private Button logoutButton;

    @FXML
    private Button VerCitas;

    private GestorClinica gestorClinica = new GestorClinica();
    private Usuario usuarioConectado;

    @FXML
    public void initialize() {
        motivoComboBox.getItems().setAll(gestorClinica.obtenerMotivos());
        this.usuarioConectado = GestorClinica.getUsuarioConectado();
        cargarAnimales();
        actualizarCitasDisponibles();
    }


    private void cargarAnimales() {
        if (usuarioConectado != null) {
            animalComboBox.getItems().setAll(
                gestorClinica.obtenerAnimalesDeUsuario(usuarioConectado.getId_usuario())
            );
        }
    }

    @FXML
    private void handleFiltroChange() {
        Motivo motivoSeleccionado = motivoComboBox.getValue();
        boolean esOtro = motivoSeleccionado != null && "Otro".equalsIgnoreCase(motivoSeleccionado.getDenominacacion());
        otroField.setVisible(esOtro);
        otroField.setManaged(esOtro);
        if (!esOtro) {
            otroField.clear();
        }
        actualizarCitasDisponibles();
    }

    private void actualizarCitasDisponibles() {
        citaComboBox.getItems().clear();
        Animal animal = animalComboBox.getValue();
        Motivo motivo = motivoComboBox.getValue();

        if (animal == null || motivo == null) {
            return;
        }

        citaComboBox.getItems().setAll(obtenerCitasDisponibles(animal, motivo));
    }

    private List<Cita> obtenerCitasDisponibles(Animal animal, Motivo motivo) {
        List<Cita> lista = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            String sql = "SELECT id_cita, fecha_hora, status, id_animal, id_veto, id_motivo FROM Cita "
                    + "WHERE (id_motivo = " + motivo.getId_motivo() + " OR id_motivo IS NULL)"
                    + " AND status = 'Disponible' "
                    + "AND (id_animal = 0 OR id_animal IS NULL OR id_animal = " + animal.getId_animal() + ")";
            ResultSet rst = cmd.executeQuery(sql);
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
    private void handleVerCitas() {
        if (usuarioConectado == null) {
            statusLabel.setText("No hay un usuario conectado.");
            return;
        }

        List<Cita> citas = obtenerCitasDeUsuario(usuarioConectado.getId_usuario());
        if (citas.isEmpty()) {
            statusLabel.setText("No tienes citas registradas.");
            return;
        }

        StringBuilder texto = new StringBuilder("Tus citas:\n");
        for (Cita cita : citas) {
            texto.append(cita.getFecha_hora())
                    .append(" - ")
                    .append(cita.getStatud())
                    .append('\n');
        }
        statusLabel.setText(texto.toString().trim());
    }

    private List<Cita> obtenerCitasDeUsuario(int idUsuario) {
        List<Cita> lista = new ArrayList<>();
        List<Animal> animales = gestorClinica.obtenerAnimalesDeUsuario(idUsuario);
        if (animales.isEmpty()) {
            return lista;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            StringBuilder animalIds = new StringBuilder();
            for (Animal animal : animales) {
                if (animalIds.length() > 0) {
                    animalIds.append(",");
                }
                animalIds.append(animal.getId_animal());
            }
            String sql = "SELECT id_cita, fecha_hora, status, id_animal, id_veto, id_motivo FROM Cita "
                    + "WHERE id_animal IN (" + animalIds.toString() + ")";
            ResultSet rst = cmd.executeQuery(sql);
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
    private void handleConfirmCita() {
        Animal animal = animalComboBox.getValue();
        Motivo motivo = motivoComboBox.getValue();
        Cita cita = citaComboBox.getValue();

        if (animal == null || motivo == null || cita == null) {
            statusLabel.setText("Selecciona un animal, un motivo y una cita.");
            return;
        }

        if (otroField.isVisible() && otroField.getText().trim().isEmpty()) {
            statusLabel.setText("Especifica el motivo.");
            return;
        }

        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            String sql = "UPDATE Cita SET id_animal = " + animal.getId_animal()
                    + ", status = 'Programada' WHERE id_cita = " + cita.getId_cita();
            cmd.executeUpdate(sql);
            cmd.close();
            cnx.close();

            statusLabel.setText("Cita reservada para " + animal.getNombre() + ".");
            actualizarCitasDisponibles();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            statusLabel.setText("Error al reservar la cita.");
        }
    }

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}