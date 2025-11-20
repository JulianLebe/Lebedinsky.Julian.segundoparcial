package laboratorio.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import laboratorio.exceptions.EnergiaInvalidaException;
import laboratorio.exceptions.NumeroSerieInvalidoException;
import laboratorio.models.*;
import laboratorio.utils.JsonService;
import laboratorio.MainApp;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class PrincipalController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEnergia;
    @FXML private TextField txtNumeroSerie;
    @FXML private TextField txtExtra;
    @FXML private Label lblExtra;
    @FXML private Label lblMensaje;

    @FXML private TableView<Robot> tablaRobots;
    @FXML private TableColumn<Robot, String> colTipo;
    @FXML private TableColumn<Robot, String> colNombre;
    @FXML private TableColumn<Robot, String> colEnergia;
    @FXML private TableColumn<Robot, String> colNumeroSerie;
    @FXML private TableColumn<Robot, String> colExtra;

    private RobotManager manager = MainApp.manager;
    private ObservableList<Robot> observableRobots = FXCollections.observableArrayList();

    private final String RUTA_JSON = "robots.json";

    @FXML
    private void initialize() {

        cbTipo.setItems(FXCollections.observableArrayList("Doméstico", "Industrial"));
        cbTipo.getSelectionModel().selectFirst();
        actualizarLabelExtra();
        cbTipo.valueProperty().addListener((obs, old, neu) -> actualizarLabelExtra());

        colTipo.setCellValueFactory(data -> {
            Robot r = data.getValue();
            String tipo = (r instanceof RobotDomestico) ? "Doméstico" : "Industrial";
            return new SimpleStringProperty(tipo);
        });

        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colEnergia.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getNivelEnergia())));
        colNumeroSerie.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getNumeroSerie())));

        colExtra.setCellValueFactory(data -> {
            Robot r = data.getValue();
            if (r instanceof RobotDomestico dom) {
                return new SimpleStringProperty("Tareas: " + dom.getCantidadTareas());
            } else if (r instanceof RobotIndustrial ind) {
                return new SimpleStringProperty("Carga: " + ind.getCapacidadCarga() + " kg");
            }
            return new SimpleStringProperty("");
        });

        tablaRobots.setItems(observableRobots);

        cargarDesdeJson();
    }

    private void actualizarLabelExtra() {
        if ("Industrial".equals(cbTipo.getValue())) {
            lblExtra.setText("Capacidad carga (kg):");
        } else {
            lblExtra.setText("Cantidad tareas:");
        }
    }

    @FXML
    private void onAgregar() {
        lblMensaje.setText("");
        try {
            Robot r = crearRobotDesdeCampos();
            manager.agregarRobot(r);
            observableRobots.add(r);
            guardarEnJson();
            limpiarCampos();
            lblMensaje.setText("Robot agregado correctamente.");
        } catch (Exception e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onModificar() {
        lblMensaje.setText("");

        Robot seleccionado = tablaRobots.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un robot para modificar.");
            return;
        }

        try {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) throw new IllegalArgumentException("Nombre obligatorio.");

            int energia = parseEnergia(txtEnergia.getText());
            int numeroSerie = seleccionado.getNumeroSerie();

            String tipo = cbTipo.getValue();

            if ("Doméstico".equals(tipo)) {
                int tareas = parseEntero(txtExtra.getText(), "Cantidad de tareas");

                if (seleccionado instanceof RobotDomestico dom) {
                    dom.setNombre(nombre);
                    dom.setNivelEnergia(energia);
                    dom.setCantidadTareas(tareas);
                } else {
                    RobotDomestico nuevo = new RobotDomestico(nombre, energia, numeroSerie, tareas);
                    manager.reemplazarRobot(seleccionado, nuevo);
                    observableRobots.set(tablaRobots.getSelectionModel().getSelectedIndex(), nuevo);
                }

            } else {
                double carga = parseDouble(txtExtra.getText(), "Capacidad de carga");

                if (seleccionado instanceof RobotIndustrial ind) {
                    ind.setNombre(nombre);
                    ind.setNivelEnergia(energia);
                    ind.setCapacidadCarga(carga);
                } else {
                    RobotIndustrial nuevo = new RobotIndustrial(nombre, energia, numeroSerie, carga);
                    manager.reemplazarRobot(seleccionado, nuevo);
                    observableRobots.set(tablaRobots.getSelectionModel().getSelectedIndex(), nuevo);
                }
            }

            tablaRobots.refresh();
            guardarEnJson();
            lblMensaje.setText("Robot modificado correctamente.");

        } catch (Exception e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        lblMensaje.setText("");

        Robot seleccionado = tablaRobots.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un robot para eliminar.");
            return;
        }

        manager.eliminarRobot(seleccionado);
        observableRobots.remove(seleccionado);

        try {
            guardarEnJson();
        } catch (IOException e) {
            lblMensaje.setText("Error guardando JSON: " + e.getMessage());
        }
    }

    @FXML
    private void onVerEnergiaBaja() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/laboratorio/views/bajaEnergia.fxml"));
            Parent root = loader.load();

            RobotsBajaEnergiaController controller = loader.getController();
            controller.setRobots(manager.getRobotsEnergiaBaja());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Robots con energía baja");
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            lblMensaje.setText("Error abriendo ventana de energía baja: " + e.getMessage());
        }
    }


    private Robot crearRobotDesdeCampos() throws Exception {

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) throw new IllegalArgumentException("Nombre obligatorio.");

        int energia = parseEnergia(txtEnergia.getText());
        int numeroSerie = parseNumeroSerie(txtNumeroSerie.getText());
        String tipo = cbTipo.getValue();

        if ("Doméstico".equals(tipo)) {
            int tareas = parseEntero(txtExtra.getText(), "Cantidad de tareas");
            return new RobotDomestico(nombre, energia, numeroSerie, tareas);
        } else {
            double carga = parseDouble(txtExtra.getText(), "Capacidad de carga");
            return new RobotIndustrial(nombre, energia, numeroSerie, carga);
        }
    }

    private int parseEnergia(String texto) throws EnergiaInvalidaException {
        try {
            int valor = Integer.parseInt(texto);
            if (valor < 0 || valor > 100) throw new EnergiaInvalidaException("La energía debe estar entre 0 y 100.");
            return valor;
        } catch (NumberFormatException e) {
            throw new EnergiaInvalidaException("Energía inválida.");
        }
    }

    private int parseNumeroSerie(String texto) throws NumeroSerieInvalidoException {
        try {
            int valor = Integer.parseInt(texto);
            if (valor <= 0) throw new NumeroSerieInvalidoException("El número de serie debe ser positivo.");
            return valor;
        } catch (NumberFormatException e) {
            throw new NumeroSerieInvalidoException("Número de serie inválido.");
        }
    }

    private int parseEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " inválido.");
        }
    }

    private double parseDouble(String texto, String campo) {
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " inválido.");
        }
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtEnergia.clear();
        txtNumeroSerie.clear();
        txtExtra.clear();
    }

    private void cargarDesdeJson() {
        try {
            List<Robot> lista = JsonService.cargar(RUTA_JSON);
            manager.setRobots(lista);
            observableRobots.setAll(lista);
        } catch (IOException e) {
        }
    }

    private void guardarEnJson() throws IOException {
        JsonService.guardar(RUTA_JSON, manager.getRobots());
    }
}

