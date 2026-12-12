package cl.duoc.supermercado.controller;

import cl.duoc.supermercado.model.Producto;
import cl.duoc.supermercado.model.ProductoNoPerecible;
import cl.duoc.supermercado.model.ProductoPerecible;
import cl.duoc.supermercado.model.Proveedor;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtRutProveedor;
    @FXML private TextField txtRazonSocial;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDiasVidaUtil;
    @FXML private CheckBox chkRefrigeracion;
    @FXML private TextField txtPesoGramos;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private Label lblError;

    private Producto resultado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(ProductoPerecible.TIPO, ProductoNoPerecible.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(
                Producto.ESTADO_INGRESADO, Producto.ESTADO_EN_SALA, Producto.ESTADO_RETIRADO));
        cbCategoria.setItems(FXCollections.observableArrayList("Abarrotes", "Aseo", "Bebidas"));
        actualizarCamposPorTipo();
    }

    public void cargarProducto(Producto producto) {
        if (producto == null) {
            cbEstado.setValue(Producto.ESTADO_INGRESADO);
            cbEstado.setDisable(true);
            return;
        }
        cbTipo.setValue(producto.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(producto.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(producto.getNombre());
        txtPrecioBase.setText(String.valueOf(producto.getPrecioBase()));
        cbEstado.setValue(producto.getEstado());
        txtRutProveedor.setText(producto.getProveedor().getRut());
        txtRazonSocial.setText(producto.getProveedor().getRazonSocial());
        txtTelefono.setText(producto.getProveedor().getTelefono());

        if (producto instanceof ProductoPerecible perecible) {
            txtDiasVidaUtil.setText(String.valueOf(perecible.getDiasVidaUtil()));
            chkRefrigeracion.setSelected(perecible.isRequiereRefrigeracion());
        } else if (producto instanceof ProductoNoPerecible noPerecible) {
            txtPesoGramos.setText(String.valueOf(noPerecible.getPesoGramos()));
            cbCategoria.setValue(noPerecible.getCategoria());
        }
    }

    public Producto getResultado() {
        return resultado;
    }

    @FXML
    private void onGuardar() {
        try {
            resultado = crearDesdeFormulario();
            cerrar();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private Producto crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }
        double precioBase = leerNumero(txtPrecioBase, "Precio base");
        Proveedor proveedor = new Proveedor(txtRutProveedor.getText(), txtRazonSocial.getText(), txtTelefono.getText());

        if (ProductoPerecible.TIPO.equals(tipo)) {
            int dias = (int) leerNumero(txtDiasVidaUtil, "Días vida útil");
            return new ProductoPerecible(txtCodigo.getText(), txtNombre.getText(), precioBase,
                    cbEstado.getValue(), proveedor, dias, chkRefrigeracion.isSelected());
        }
        double peso = leerNumero(txtPesoGramos, "Peso gramos");
        return new ProductoNoPerecible(txtCodigo.getText(), txtNombre.getText(), precioBase,
                cbEstado.getValue(), proveedor, peso, cbCategoria.getValue());
    }

    private double leerNumero(TextField campo, String nombreCampo) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + ": debe ser un número.");
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPerecible = ProductoPerecible.TIPO.equals(cbTipo.getValue());
        boolean esNoPerecible = ProductoNoPerecible.TIPO.equals(cbTipo.getValue());
        txtDiasVidaUtil.setDisable(!esPerecible);
        chkRefrigeracion.setDisable(!esPerecible);
        txtPesoGramos.setDisable(!esNoPerecible);
        cbCategoria.setDisable(!esNoPerecible);
    }

    private void cerrar() {
        ((Stage) cbTipo.getScene().getWindow()).close();
    }
}
