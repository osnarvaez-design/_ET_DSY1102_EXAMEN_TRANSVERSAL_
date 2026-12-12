package cl.duoc.supermercado.controller;

import cl.duoc.supermercado.dao.PersistenciaException;
import cl.duoc.supermercado.model.Producto;
import cl.duoc.supermercado.repository.ProductoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    private ProductoRepository repository;
    private FilteredList<Producto> listaFiltrada;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colValor;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty("$" + Math.round(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            if (listaFiltrada != null) {
                listaFiltrada.setPredicate(p -> p.coincide(nuevo));
            }
        });
    }

    public void setRepository(ProductoRepository repository) {
        this.repository = repository;
        listaFiltrada = new FilteredList<>(repository.obtenerTodos(), p -> true);
        tabla.setItems(listaFiltrada);
        try {
            repository.cargar();
        } catch (PersistenciaException e) {
            mostrarMensaje("Error de conexión: " + e.getMessage(), "error");
        }
    }

    @FXML
    private void onNuevo() {
        guardar(null);
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un producto de la tabla.", "error");
        } else {
            guardar(seleccionado);
        }
    }

    private void guardar(Producto original) {
        Producto producto = abrirFormulario(original);
        if (producto == null) {
            return;
        }
        try {
            if (original == null) {
                repository.agregar(producto);
            } else {
                repository.actualizar(producto);
            }
            mostrarMensaje("Guardado: " + producto.generarEtiqueta(), "exito");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), "error");
        }
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un producto de la tabla.", "error");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + seleccionado.getNombre() + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminar(seleccionado);
                mostrarMensaje("Eliminado: " + seleccionado.getCodigo(), "exito");
            } catch (PersistenciaException e) {
                mostrarMensaje(e.getMessage(), "error");
            }
        }
    }

    private Producto abrirFormulario(Producto producto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/supermercado/view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/supermercado/view/estilos.css").toExternalForm());

            FormularioController formulario = loader.getController();
            formulario.cargarProducto(producto);

            Stage ventana = new Stage();
            ventana.setTitle(producto == null ? "Registrar producto" : "Editar producto");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(scene);
            ventana.showAndWait();

            return formulario.getResultado();
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), "error");
            return null;
        }
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("exito", "error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
