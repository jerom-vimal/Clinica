package com.mycompany.clinica;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class SecondaryController {

    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\robin\\OneDrive\\Documents\\robin\\5if\\prog_orientada_objeto\\proyecto\\Clinica\\base.db";

    @FXML
    private ComboBox<Animal> animalComboBox;

    @FXML
    private ComboBox<Motivo> motivoComboBox;

    @FXML
    private TextField otroField;

    @FXML
    private ComboBox<Cita> citaComboBox;

    @FXML
    private ListView<Cita> misCitasListView;

    @FXML
    private Label statusLabel;

    @FXML
    private Button confirmButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button logoutButton;

    private GestorClinica gestorClinica = new GestorClinica();
    private Usuario usuarioConectado;

    @FXML
    public void initialize() {
        this.usuarioConectado = GestorClinica.getUsuarioConectado();
        
        misCitasListView.setPlaceholder(new Label("No tienes citas registradas."));
        misCitasListView.setCellFactory(listView -> crearCeldaMisCitas());
        misCitasListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, citaAnterior, citaSeleccionada) ->
                        cancelButton.setDisable(!esProgramada(citaSeleccionada))
        );

        animalComboBox.setCellFactory(listView -> crearCeldaAnimal());
        animalComboBox.setButtonCell(crearCeldaAnimal());

        motivoComboBox.setCellFactory(listView -> crearCeldaMotivo());
        motivoComboBox.setButtonCell(crearCeldaMotivo());
        motivoComboBox.getItems().setAll(gestorClinica.obtenerMotivos());

        citaComboBox.setCellFactory(listView -> crearCeldaCita());
        citaComboBox.setButtonCell(crearCeldaCita());

        cargarAnimales();
        cargarCitasUsuario();
        actualizarCitasDisponibles();
    }

    private ListCell<Animal> crearCeldaAnimal() {
        return new ListCell<Animal>() {
            @Override
            protected void updateItem(Animal animal, boolean empty) {
                super.updateItem(animal, empty);
                if (empty || animal == null) {
                    setText(null);
                } else {
                    setText(animal.getNombre());
                }
            }
        };
    }

    private ListCell<Motivo> crearCeldaMotivo() {
        return new ListCell<Motivo>() {
            @Override
            protected void updateItem(Motivo motivo, boolean empty) {
                super.updateItem(motivo, empty);
                if (empty || motivo == null) {
                    setText(null);
                } else {
                    setText(motivo.getDenominacacion());
                }
            }
        };
    }

    private ListCell<Cita> crearCeldaCita() {
        return new ListCell<Cita>() {
            @Override
            protected void updateItem(Cita cita, boolean empty) {
                super.updateItem(cita, empty);
                if (empty || cita == null) {
                    setText(null);
                } else {
                    setText(cita.getFecha_hora());
                }
            }
        };
    }

    private ListCell<Cita> crearCeldaMisCitas() {
        return new ListCell<Cita>() {
            @Override
            protected void updateItem(Cita cita, boolean empty) {
                super.updateItem(cita, empty);
                if (empty || cita == null) {
                    setText(null);
                } else {
                    setText(cita.getFecha_hora() + " - " + cita.getStatud());
                }
            }
        };
    }


    private void cargarAnimales() {
        if (usuarioConectado != null) {
            animalComboBox.getItems().setAll(
                gestorClinica.obtenerAnimalesDeUsuario(usuarioConectado.getId_usuario())
            );
        }
    }

    private void cargarCitasUsuario() {
        if (usuarioConectado != null) {
            misCitasListView.getItems().setAll(
                    obtenerCitasDeUsuario(usuarioConectado.getId_usuario())
            );
        }
    }

    @FXML
    private void handleAnimalChange() {
        actualizarCitasDisponibles();
    }

    @FXML
    private void handleMotivoChange() {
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
        boolean filtrosCompletos = animal != null && motivo != null;
        citaComboBox.setDisable(!filtrosCompletos);

        if (!filtrosCompletos) {
            citaComboBox.setPromptText("Selecciona un animal y un motivo");
            return;
        }

        List<Cita> citas = obtenerCitasDisponibles(animal, motivo);
        citaComboBox.getItems().setAll(citas);
        if (citas.isEmpty()) {
            citaComboBox.setPromptText("No hay citas disponibles");
        } else {
            citaComboBox.setPromptText("Seleccionar una cita");
        }
    }

    private List<Cita> obtenerCitasDisponibles(Animal animal, Motivo motivo) {
        List<Cita> lista = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            Connection cnx = DriverManager.getConnection(DB_URL);
            Statement cmd = cnx.createStatement();
            String sql = "SELECT id_cita, fecha_hora, status, id_animal, id_veto, id_motivo FROM Cita "
                    + "WHERE (id_motivo = " + motivo.getId_motivo() + " OR id_motivo IS NULL)"
                    + " AND LOWER(TRIM(status)) = 'disponible' "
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
            statusLabel.setText("No se pudieron cargar las citas disponibles.");
        }
        return lista;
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
                    + ", id_motivo = " + motivo.getId_motivo()
                    + ", status = 'Programada' WHERE id_cita = " + cita.getId_cita();
            cmd.executeUpdate(sql);
            cmd.close();
            cnx.close();

            cargarCitasUsuario();
            statusLabel.setText("Cita reservada para " + animal.getNombre() + ".");
            actualizarCitasDisponibles();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            statusLabel.setText("Error al reservar la cita.");
        }
    }

    @FXML
    private void handleCancelCita() {
        Cita cita = misCitasListView.getSelectionModel().getSelectedItem();
        if (!esProgramada(cita)) {
            statusLabel.setText("Selecciona una cita programada para cancelarla.");
            return;
        }

        String sql = "UPDATE Cita SET id_animal = NULL, id_motivo = NULL, status = 'Disponible' "
                + "WHERE id_cita = ? "
                + "AND LOWER(TRIM(status, char(9) || char(10) || char(13) || ' ')) = 'programada'";
        try (Connection cnx = DriverManager.getConnection(DB_URL);
                PreparedStatement cmd = cnx.prepareStatement(sql)) {
            cmd.setInt(1, cita.getId_cita());
            if (cmd.executeUpdate() != 1) {
                statusLabel.setText("La cita ya no está programada y no se pudo cancelar.");
            } else {
                statusLabel.setText("Cita cancelada y disponible de nuevo.");
            }
            cargarCitasUsuario();
            actualizarCitasDisponibles();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            statusLabel.setText("Error al cancelar la cita.");
        }
    }

    private boolean esProgramada(Cita cita) {
        return cita != null && cita.getStatud() != null
                && "Programada".equalsIgnoreCase(cita.getStatud().trim());
    }

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}