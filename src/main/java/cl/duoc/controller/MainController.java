package cl.duoc.controller;

import cl.duoc.dao.MascotaDao;
import cl.duoc.dao.MascotaDaoImpl;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Gato;
import cl.duoc.model.Mascota;
import cl.duoc.model.Perro;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, Number> colResultado;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private VBox camposPerro;
    @FXML private VBox camposGato;
    @FXML private TextField txtPesoPerro;
    @FXML private TextField txtPesoGato;
    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private Label lblSeleccionTipo;

    private final MascotaDao dao = new MascotaDaoImpl();
    private final ObservableList<Mascota> mascotas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Perro.TIPO, Gato.TIPO));
        lblSeleccionTipo.visibleProperty().bind(cmbTipo.valueProperty().isNull());
        camposPerro.visibleProperty().bind(cmbTipo.valueProperty().isEqualTo(Perro.TIPO));
        camposGato.visibleProperty().bind(cmbTipo.valueProperty().isEqualTo(Gato.TIPO));
        lblSeleccionTipo.managedProperty().bind(lblSeleccionTipo.visibleProperty());
        camposPerro.managedProperty().bind(camposPerro.visibleProperty());
        camposGato.managedProperty().bind(camposGato.visibleProperty());

        colCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigo()));
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getNombre()));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getTipo()));
        colResultado.setCellValueFactory(celda -> new SimpleDoubleProperty(obtenerPeso(celda.getValue())));

        FilteredList<Mascota> filtradas = new FilteredList<>(mascotas);
        SortedList<Mascota> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblMascotas.comparatorProperty());
        tblMascotas.setItems(ordenadas);
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> {
            String filtro = actual.strip().toLowerCase(Locale.ROOT);
            filtradas.setPredicate(mascota -> filtro.isEmpty()
                    || coincide(mascota.getCodigo(), filtro)
                    || coincide(mascota.getNombre(), filtro));
        });

        var seleccion = tblMascotas.getSelectionModel();
        seleccion.selectedItemProperty().addListener((observable, anterior, actual) -> mostrarMascota(actual));
        btnEliminar.disableProperty().bind(seleccion.selectedItemProperty().isNull()
                .or(btnGuardar.disableProperty()));
        btnNuevo.setOnAction(evento -> limpiarFormulario());
        btnCancelar.setOnAction(evento -> limpiarFormulario());
        btnGuardar.setOnAction(evento -> guardar());
        btnEliminar.setOnAction(evento -> eliminar());

        cargarMascotas("");
    }

    private static boolean coincide(String texto, String filtro) {
        return texto != null && texto.toLowerCase(Locale.ROOT).contains(filtro);
    }

    private static double obtenerPeso(Mascota mascota) {
        return switch (mascota) {
            case Perro perro -> perro.getPeso();
            case Gato gato -> gato.getPeso();
            default -> throw new IllegalArgumentException("Tipo de mascota desconocido.");
        };
    }

    private void mostrarMascota(Mascota mascota) {
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.setValue(null);
        txtPesoPerro.clear();
        txtPesoGato.clear();
        if (mascota != null) {
            txtCodigo.setText(mascota.getCodigo());
            txtNombre.setText(mascota.getNombre());
            cmbTipo.setValue(mascota.getTipo());
            campoPeso(mascota.getTipo()).setText(Double.toString(obtenerPeso(mascota)));
        }
    }

    private void limpiarFormulario() {
        tblMascotas.getSelectionModel().clearSelection();
        mostrarMascota(null);
        lblMensaje.setText("");
        txtCodigo.requestFocus();
    }

    private TextField campoPeso(String tipo) {
        return Perro.TIPO.equals(tipo) ? txtPesoPerro : txtPesoGato;
    }

    private void guardar() {
        String codigo = txtCodigo.getText().strip();
        String nombre = txtNombre.getText().strip();
        String tipo = cmbTipo.getValue();
        if (codigo.isEmpty() || nombre.isEmpty() || tipo == null) {
            lblMensaje.setText("Ingresa el código, el nombre y el tipo de mascota.");
            return;
        }

        TextField campo = campoPeso(tipo);
        double peso;
        try {
            peso = new BigDecimal(campo.getText().strip().replace(',', '.')).doubleValue();
        } catch (NumberFormatException e) {
            peso = Double.NaN;
        }
        if (!Double.isFinite(peso) || peso <= 0) {
            lblMensaje.setText("Ingresa un peso mayor que cero.");
            campo.requestFocus();
            return;
        }

        Mascota seleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        boolean nueva = seleccionada == null;
        long id = nueva ? 0 : seleccionada.getId();
        Mascota mascota = Perro.TIPO.equals(tipo)
                ? new Perro(id, codigo, nombre, peso)
                : new Gato(id, codigo, nombre, peso);

        ejecutar("Guardando mascota…", () -> {
            if (nueva) {
                dao.insertar(mascota);
            } else {
                dao.actualizar(mascota);
            }
            return null;
        }, resultado -> {
            limpiarFormulario();
            if (!nueva) {
                mascotas.set(mascotas.indexOf(seleccionada), mascota);
            }
            cargarMascotas(nueva ? "Mascota registrada." : "Mascota actualizada.");
        });
    }

    private void eliminar() {
        Mascota mascota = tblMascotas.getSelectionModel().getSelectedItem();
        if (mascota == null) {
            return;
        }

        int id;
        try {
            id = Math.toIntExact(mascota.getId());
        } catch (ArithmeticException e) {
            lblMensaje.setText("El identificador excede el rango admitido para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + mascota.getNombre() + " (" + mascota.getCodigo() + ")?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmacion.initOwner(tblMascotas.getScene().getWindow());
        confirmacion.setTitle("Eliminar mascota");
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        ejecutar("Eliminando mascota…", () -> {
            dao.eliminar(id);
            return null;
        }, resultado -> {
            limpiarFormulario();
            mascotas.remove(mascota);
            cargarMascotas("Mascota eliminada.");
        });
    }

    private void cargarMascotas(String mensaje) {
        String prefijo = mensaje.isEmpty() ? "" : mensaje + " ";
        ejecutar(prefijo + "Cargando mascotas…", dao::obtenerTodos, lista -> {
            mascotas.setAll(lista);
            lblMensaje.setText(mensaje);
        }, prefijo);
    }

    private <T> void ejecutar(String progreso, Callable<T> operacion, Consumer<T> alCompletar) {
        ejecutar(progreso, operacion, alCompletar, "");
    }

    private <T> void ejecutar(String progreso, Callable<T> operacion, Consumer<T> alCompletar,
                              String prefijoError) {
        Task<T> tarea = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operacion.call();
            }
        };

        bloquearControles(true);
        lblMensaje.setText(progreso);
        tarea.setOnSucceeded(evento -> {
            bloquearControles(false);
            alCompletar.accept(tarea.getValue());
        });
        tarea.setOnFailed(evento -> {
            bloquearControles(false);
            Throwable error = tarea.getException();
            if (error instanceof PersistenciaException) {
                lblMensaje.setText(prefijoError + error.getMessage());
            } else {
                System.getLogger(MainController.class.getName()).log(
                        System.Logger.Level.ERROR, "Falló la operación de mascotas.", error);
                lblMensaje.setText(prefijoError + "Ocurrió un error al procesar la operación.");
            }
        });

        Thread hilo = new Thread(tarea, "persistencia-mascotas");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void bloquearControles(boolean bloquear) {
        tblMascotas.setDisable(bloquear);
        txtBuscar.setDisable(bloquear);
        txtCodigo.setDisable(bloquear);
        txtNombre.setDisable(bloquear);
        cmbTipo.setDisable(bloquear);
        camposPerro.setDisable(bloquear);
        camposGato.setDisable(bloquear);
        btnNuevo.setDisable(bloquear);
        btnGuardar.setDisable(bloquear);
        btnCancelar.setDisable(bloquear);
    }
}
