package laboratorio.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import laboratorio.models.Robot;
import laboratorio.utils.CsvService;
import javafx.beans.property.SimpleStringProperty;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class RobotsBajaEnergiaController {

    @FXML private TableView<Robot> tablaBajos;
    @FXML private TableColumn<Robot, String> colNombre;
    @FXML private TableColumn<Robot, String> colEnergia;
    @FXML private TableColumn<Robot, String> colNumeroSerie;
    @FXML private Label lblMensaje;

    private ObservableList<Robot> observableBajos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colEnergia.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getNivelEnergia())));
        colNumeroSerie.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getNumeroSerie())));
        tablaBajos.setItems(observableBajos);
    }

    public void setRobots(List<Robot> robots) {
        observableBajos.setAll(robots);
    }

    @FXML
    private void onGuardarCsv() {
        lblMensaje.setText("");

        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar robots de baja energía");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));

        File file = fc.showSaveDialog(tablaBajos.getScene().getWindow());

        if (file != null) {
            try {
                CsvService.guardarCSV(file.getAbsolutePath(), observableBajos);
                lblMensaje.setText("Archivo guardado correctamente.");
            } catch (IOException e) {
                lblMensaje.setText("Error guardando CSV: " + e.getMessage());
            }
        }
    }
}
