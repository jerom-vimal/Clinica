package com.mycompany.clinica;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class VeterinarioController {

    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\robin\\OneDrive\\Documents\\robin\\5if\\prog_orientada_objeto\\proyecto\\Clinica\\base.db";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    private ListView<CitaVeterinaria> citasListView;

    @FXML
    private Button cancelButton;

    @FXML
    private DatePicker availabilityDatePicker;

    @FXML
    private TextField availabilityTimeField;

    @FXML
    private Label statusLabel;

    private Usuario veterinario;

    @FXML
    public void initialize() {
        veterinario = GestorClinica.getUsuarioConectado();
        citasListView.setPlaceholder(new Label("No hay citas para mostrar."));
        citasListView.setCellFactory(list -> new ListCell<CitaVeterinaria>() {
            @Override
            protected void updateItem(CitaVeterinaria cita, boolean empty) {
                super.updateItem(cita, empty);
                setText(empty || cita == null ? null : cita.toString());
            }
        });
        citasListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionada) ->
                        cancelButton.setDisable(!esProgramada(seleccionada))
        );

        if (veterinario == null || !"veterinario".equalsIgnoreCase(veterinario.getRol())) {
            statusLabel.setText("La sesión de veterinario no es válida.");
            citasListView.setDisable(true);
            cancelButton.setDisable(true);
            availabilityDatePicker.setDisable(true);
            availabilityTimeField.setDisable(true);
            return;
        }
        cargarCitas();
    }

    private void cargarCitas() {
        String sql = "SELECT c.id_cita, c.fecha_hora, c.status, c.id_animal, c.id_veto, c.id_motivo, "
                + "a.nombre AS animal_nombre, u.nombre AS cliente_nombre, u.apellido AS cliente_apellido, "
                + "m.denominacion AS motivo_nombre "
                + "FROM Cita c "
                + "LEFT JOIN Animal a ON a.id_animal = c.id_animal "
                + "LEFT JOIN Usuario u ON u.id_usuario = a.id_usuario "
                + "LEFT JOIN Motivo m ON m.id_motivo = c.id_motivo "
                + "WHERE c.id_veto = ? ORDER BY c.fecha_hora";
        List<CitaVeterinaria> citas = new ArrayList<>();
        try (Connection cnx = DriverManager.getConnection(DB_URL);
                PreparedStatement cmd = cnx.prepareStatement(sql)) {
            cmd.setInt(1, veterinario.getId_usuario());
            try (ResultSet rst = cmd.executeQuery()) {
                while (rst.next()) {
                    citas.add(new CitaVeterinaria(
                            rst.getInt("id_cita"),
                            rst.getString("fecha_hora"),
                            rst.getString("status"),
                            rst.getInt("id_animal"),
                            rst.getInt("id_veto"),
                            rst.getInt("id_motivo"),
                            rst.getString("animal_nombre"),
                            nombreCompleto(rst.getString("cliente_nombre"), rst.getString("cliente_apellido")),
                            rst.getString("motivo_nombre")
                    ));
                }
            }
            citasListView.getItems().setAll(citas);
        } catch (SQLException ex) {
            System.err.println("Error al cargar las citas del veterinario: " + ex.getMessage());
            statusLabel.setText("No se pudieron cargar las citas.");
        }
    }

    @FXML
    private void handleCancelCita() {
        CitaVeterinaria cita = citasListView.getSelectionModel().getSelectedItem();
        if (!esProgramada(cita)) {
            statusLabel.setText("Selecciona una cita programada para cancelarla.");
            return;
        }

        String sql = "UPDATE Cita SET status = 'Cancelada' "
                + "WHERE id_cita = ? AND id_veto = ? "
                + "AND LOWER(TRIM(status)) = 'programada'";
        try (Connection cnx = DriverManager.getConnection(DB_URL);
                PreparedStatement cmd = cnx.prepareStatement(sql)) {
            cmd.setInt(1, cita.getId_cita());
            cmd.setInt(2, veterinario.getId_usuario());
            if (cmd.executeUpdate() == 1) {
                statusLabel.setText("La cita fue cancelada.");
                cargarCitas();
            } else {
                statusLabel.setText("La cita ya no está programada y no se pudo cancelar.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al cancelar la cita: " + ex.getMessage());
            statusLabel.setText("Error al cancelar la cita.");
        }
    }

    @FXML
    private void handleAddAvailability() {
        LocalDate date = availabilityDatePicker.getValue();
        LocalTime time;
        try {
            time = LocalTime.parse(availabilityTimeField.getText().trim(), TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            statusLabel.setText("Introduce una hora válida en formato HH:mm.");
            return;
        }

        if (date == null) {
            statusLabel.setText("Selecciona una fecha para la disponibilidad.");
            return;
        }

        LocalDateTime dateTime = LocalDateTime.of(date, time);
        if (!dateTime.isAfter(LocalDateTime.now())) {
            statusLabel.setText("La disponibilidad debe ser en el futuro.");
            return;
        }

        String fechaHora = dateTime.format(DATE_TIME_FORMAT);
        String sql = "INSERT INTO Cita (fecha_hora, status, id_animal, id_veto, id_motivo) "
                + "SELECT ?, 'Disponible', NULL, ?, NULL "
                + "WHERE NOT EXISTS (SELECT 1 FROM Cita "
                + "WHERE id_veto = ? AND datetime(fecha_hora) = datetime(?))";
        try (Connection cnx = DriverManager.getConnection(DB_URL);
                PreparedStatement cmd = cnx.prepareStatement(sql)) {
            cmd.setString(1, fechaHora);
            cmd.setInt(2, veterinario.getId_usuario());
            cmd.setInt(3, veterinario.getId_usuario());
            cmd.setString(4, fechaHora);
            if (cmd.executeUpdate() == 1) {
                statusLabel.setText("Nueva disponibilidad agregada.");
                availabilityTimeField.clear();
                cargarCitas();
            } else {
                statusLabel.setText("Ya existe una cita para esa fecha y hora.");
            }
        } catch (SQLException ex) {
            System.err.println("Error al agregar disponibilidad: " + ex.getMessage());
            statusLabel.setText("No se pudo agregar la disponibilidad.");
        }
    }

    private String nombreCompleto(String nombre, String apellido) {
        if (nombre == null) {
            return null;
        }
        return apellido == null || apellido.isEmpty() ? nombre : nombre + " " + apellido;
    }

    private boolean esProgramada(Cita cita) {
        return cita != null && cita.getStatud() != null
                && "Programada".equalsIgnoreCase(cita.getStatud().trim());
    }

    @FXML
    private void switchToPrimary() throws IOException {
        GestorClinica.setUsuarioConectado(null);
        App.setRoot("primary");
    }

    private static class CitaVeterinaria extends Cita {

        private final String animalNombre;
        private final String clienteNombre;
        private final String motivoNombre;

        CitaVeterinaria(int idCita, String fechaHora, String status, int idAnimal, int idVeto,
                int idMotivo, String animalNombre, String clienteNombre, String motivoNombre) {
            super(idCita, fechaHora, status, idAnimal, idVeto, idMotivo);
            this.animalNombre = animalNombre;
            this.clienteNombre = clienteNombre;
            this.motivoNombre = motivoNombre;
        }

        @Override
        public String toString() {
            StringBuilder detalle = new StringBuilder(getFecha_hora())
                    .append(" - ").append(getStatud());
            if (animalNombre != null) {
                detalle.append(" - ").append(animalNombre);
            }
            if (clienteNombre != null) {
                detalle.append(" (").append(clienteNombre).append(")");
            }
            if (motivoNombre != null) {
                detalle.append(" - ").append(motivoNombre);
            }
            return detalle.toString();
        }
    }
}
