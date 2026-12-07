package com.mycompany.clinica;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

public class SecondaryController {

    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\jerom\\OneDrive\\Documents\\INSA_COUR\\4IF\\Mexico\\POM\\Proyecto\\Clinica\\base.db";

    @FXML
    private TilePane animalCardsPane;

    @FXML
    private TilePane motivoCardsPane;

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
    private Button deleteAnimalButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button logoutButton;

    private GestorClinica gestorClinica = new GestorClinica();
    private Usuario usuarioConectado;
    private final ToggleGroup animalToggleGroup = new ToggleGroup();
    private final ToggleGroup motivoToggleGroup = new ToggleGroup();
    private Animal animalSeleccionado;
    private Motivo motivoSeleccionado;
    private final Map<Integer, String> nombresAnimales = new HashMap<>();

    @FXML
    public void initialize() {
        this.usuarioConectado = GestorClinica.getUsuarioConectado();
        
        misCitasListView.setPlaceholder(new Label("No tienes citas registradas."));
        misCitasListView.setCellFactory(listView -> crearCeldaMisCitas());
        misCitasListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, citaAnterior, citaSeleccionada) ->
                        cancelButton.setDisable(!esProgramada(citaSeleccionada))
        );

        animalToggleGroup.selectedToggleProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado == null) {
                        animalSeleccionado = null;
                    } else {
                        animalSeleccionado = (Animal) ((ToggleButton) seleccionado).getUserData();
                    }
                    deleteAnimalButton.setDisable(seleccionado == null);
                    actualizarCitasDisponibles();
                }
        );
        motivoToggleGroup.selectedToggleProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado == null) {
                        motivoSeleccionado = null;
                    } else {
                        motivoSeleccionado = (Motivo) ((ToggleButton) seleccionado).getUserData();
                    }
                    actualizarCampoOtroMotivo();
                    actualizarCitasDisponibles();
                }
        );

        citaComboBox.setCellFactory(listView -> crearCeldaCita());
        citaComboBox.setButtonCell(crearCeldaCita());

        cargarAnimales();
        cargarMotivos();
        cargarCitasUsuario();
        actualizarCitasDisponibles();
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
                    String detalle = cita.getFecha_hora() + " - " + cita.getStatud();
                    String nombreAnimal = nombresAnimales.get(cita.getId_animal());
                    if (nombreAnimal != null && !nombreAnimal.trim().isEmpty()) {
                        detalle += " - Animal: " + nombreAnimal;
                    }
                    setText(detalle);
                }
            }
        };
    }


    private void cargarAnimales() {
        if (usuarioConectado != null) {
            for (Animal animal : gestorClinica.obtenerAnimalesDeUsuario(usuarioConectado.getId_usuario())) {
                nombresAnimales.put(animal.getId_animal(), animal.getNombre());
                ToggleButton tarjeta = crearTarjetaSeleccion(
                        animal.getNombre(),
                        detallesAnimal(animal),
                        animal,
                        animalToggleGroup
                );
                animalCardsPane.getChildren().add(tarjeta);
            }
        }
    }

    @FXML
    private void openAddAnimal() throws IOException {
        App.setRoot("add-animal");
    }

    @FXML
    private void handleDeleteAnimal() {
        if (animalSeleccionado == null) {
            statusLabel.setText("Selecciona primero el animal que quieres eliminar.");
            return;
        }
        if (usuarioConectado == null) {
            statusLabel.setText("No hay un usuario conectado.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.initOwner(deleteAnimalButton.getScene().getWindow());
        confirmation.setTitle("Eliminar animal");
        confirmation.setHeaderText("¿Eliminar a " + animalSeleccionado.getNombre() + "?");
        confirmation.setContentText("Esta acción no se puede deshacer.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        Animal animal = animalSeleccionado;
        ToggleButton tarjeta = (ToggleButton) animalToggleGroup.getSelectedToggle();
        try {
            boolean eliminado = gestorClinica.eliminarAnimalSiSinCitas(
                    animal.getId_animal(),
                    usuarioConectado.getId_usuario()
            );
            if (!eliminado) {
                statusLabel.setText(
                        "No se puede eliminar este animal porque tiene citas registradas."
                );
                return;
            }

            animalToggleGroup.selectToggle(null);
            animalToggleGroup.getToggles().remove(tarjeta);
            animalCardsPane.getChildren().remove(tarjeta);
            nombresAnimales.remove(animal.getId_animal());
            statusLabel.setText("Animal eliminado correctamente.");
        } catch (SQLException ex) {
            System.err.println("No se pudo eliminar el animal: " + ex.getMessage());
            statusLabel.setText("No se pudo eliminar el animal. Inténtalo de nuevo.");
        }
    }

    private void cargarMotivos() {
        for (Motivo motivo : gestorClinica.obtenerMotivos()) {
            String detalle = motivo.getOtra_denominacion();
            if (detalle == null || detalle.trim().isEmpty()) {
                detalle = "Motivo de consulta";
            }
            ToggleButton tarjeta = crearTarjetaSeleccion(
                    motivo.getDenominacacion(),
                    detalle,
                    motivo,
                    motivoToggleGroup
            );
            motivoCardsPane.getChildren().add(tarjeta);
        }
    }

    private ToggleButton crearTarjetaSeleccion(
            String titulo,
            String detalle,
            Object valor,
            ToggleGroup grupo) {
        Label tituloLabel = new Label(titulo);
        tituloLabel.getStyleClass().add("selection-title");
        Label detalleLabel = new Label(detalle);
        detalleLabel.getStyleClass().add("selection-detail");
        detalleLabel.setWrapText(true);

        VBox contenido = new VBox(4.0, tituloLabel, detalleLabel);
        ToggleButton tarjeta = new ToggleButton();
        tarjeta.setToggleGroup(grupo);
        tarjeta.setUserData(valor);
        tarjeta.setGraphic(contenido);
        tarjeta.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        tarjeta.setAlignment(Pos.CENTER_LEFT);
        tarjeta.setAccessibleText(titulo);
        tarjeta.setPrefWidth(180.0);
        tarjeta.setMinHeight(76.0);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.getStyleClass().add("selection-card");
        return tarjeta;
    }

    private String detallesAnimal(Animal animal) {
        List<String> detalles = new ArrayList<>();
        if (animal.getEspecie() != null && !animal.getEspecie().trim().isEmpty()) {
            detalles.add(animal.getEspecie());
        }
        if (animal.getRaza() != null && !animal.getRaza().trim().isEmpty()) {
            detalles.add(animal.getRaza());
        }
        return detalles.isEmpty() ? "Animal" : String.join(" · ", detalles);
    }

    private void cargarCitasUsuario() {
        if (usuarioConectado != null) {
            misCitasListView.getItems().setAll(
                    obtenerCitasDeUsuario(usuarioConectado.getId_usuario())
            );
        }
    }

    private void actualizarCampoOtroMotivo() {
        boolean esOtro = motivoSeleccionado != null
                && "Otro".equalsIgnoreCase(motivoSeleccionado.getDenominacacion());
        otroField.setVisible(esOtro);
        otroField.setManaged(esOtro);
        if (!esOtro) {
            otroField.clear();
        }
    }

    private void actualizarCitasDisponibles() {
        citaComboBox.getItems().clear();
        boolean filtrosCompletos = animalSeleccionado != null && motivoSeleccionado != null;
        citaComboBox.setDisable(!filtrosCompletos);

        if (!filtrosCompletos) {
            citaComboBox.setPromptText("Selecciona un animal y un motivo");
            return;
        }

        List<Cita> citas = obtenerCitasDisponibles(animalSeleccionado, motivoSeleccionado);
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
        Animal animal = animalSeleccionado;
        Motivo motivo = motivoSeleccionado;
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