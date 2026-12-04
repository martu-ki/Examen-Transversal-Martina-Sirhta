package cl.duoc.controller;

import cl.duoc.model.Gato;
import cl.duoc.model.Mascota;
import cl.duoc.model.Perro;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class MainController {
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView tblMascotas;
    @FXML
    private TableColumn<Mascota, String> colCodigo;
    @FXML
    private TableColumn<Mascota, String> colNombre;
    @FXML
    private TableColumn<Mascota, String> colTipo;
    @FXML
    private TableColumn<Mascota, String> colResultado;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private VBox camposPerro;
    @FXML
    private VBox camposGato;
    @FXML
    private Button btnNuevo;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblMensaje;
    @FXML
    private Label lblSeleccionTipo;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Perro.TIPO, Gato.TIPO));

        lblSeleccionTipo.visibleProperty().bind(cmbTipo.valueProperty().isNull());
        camposPerro.visibleProperty().bind(cmbTipo.valueProperty().isEqualTo(Perro.TIPO));
        camposGato.visibleProperty().bind(cmbTipo.valueProperty().isEqualTo(Gato.TIPO));

        lblSeleccionTipo.managedProperty().bind(lblSeleccionTipo.visibleProperty());
        camposPerro.managedProperty().bind(camposPerro.visibleProperty());
        camposGato.managedProperty().bind(camposGato.visibleProperty());
    }
}
