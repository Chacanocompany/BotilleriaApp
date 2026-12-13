package botilleria.controller;

import java.time.format.DateTimeFormatter;

import botilleria.exception.RepositorioException;
import botilleria.model.IngresoMercaderia;
import botilleria.model.Producto;
import botilleria.model.Proveedor;
import botilleria.repository.IngresoRepository;
import botilleria.repository.ProductoRepository;
import botilleria.repository.Repositorios;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class IngresoController {

    @FXML private ComboBox<Producto> cmbProductoIngreso;
    @FXML private Label lblStockActual;
    @FXML private Spinner<Integer> spnCantidadIngreso;
    @FXML private TextField txtProveedor;
    @FXML private Button btnRegistrarIngreso;
    @FXML private Button btnLimpiarIngreso;
    @FXML private TableView<IngresoMercaderia> tblIngresos;
    @FXML private TableColumn<IngresoMercaderia, String> colIngresoFecha;
    @FXML private TableColumn<IngresoMercaderia, String> colIngresoProducto;
    @FXML private TableColumn<IngresoMercaderia, Integer> colIngresoCantidad;
    @FXML private TableColumn<IngresoMercaderia, String> colIngresoProveedor;

    private final ProductoRepository productoRepo = Repositorios.producto();
    private final IngresoRepository ingresoRepo = Repositorios.ingreso();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML
    public void initialize() {
        spnCantidadIngreso.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 1));

        colIngresoFecha.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFecha().format(formatoFecha)));
        colIngresoProducto.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colIngresoCantidad.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colIngresoProveedor.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProveedor().getNombre()));

        cmbProductoIngreso.valueProperty().addListener((obs, anterior, producto) ->
                lblStockActual.setText(producto == null ? "-" : String.valueOf(producto.getStock())));

        btnRegistrarIngreso.setOnAction(e -> registrar());
        btnLimpiarIngreso.setOnAction(e -> limpiar());

        cargarProductos();
        cargarIngresos();
    }

    private void cargarProductos() {
        cmbProductoIngreso.setItems(FXCollections.observableArrayList(productoRepo.listar()));
    }

    private void cargarIngresos() {
        tblIngresos.setItems(FXCollections.observableArrayList(ingresoRepo.listarUltimos()));
    }

    private void registrar() {
        Producto producto = cmbProductoIngreso.getValue();
        String nombreProveedor = txtProveedor.getText().trim();
        if (producto == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un producto.");
            return;
        }
        if (nombreProveedor.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Ingrese el nombre del proveedor.");
            return;
        }
        int cantidad;
        try {
            // se lee el texto del editor por si el usuario escribió y no presionó Enter
            cantidad = Integer.parseInt(spnCantidadIngreso.getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            alerta(Alert.AlertType.WARNING, "La cantidad debe ser un número entero.");
            return;
        }
        if (cantidad <= 0) {
            alerta(Alert.AlertType.WARNING, "La cantidad debe ser mayor a 0.");
            return;
        }

        try {
            ingresoRepo.registrar(new IngresoMercaderia(producto, cantidad, new Proveedor(0, nombreProveedor)));
        } catch (RepositorioException ex) {
            alerta(Alert.AlertType.ERROR, ex.getMessage());
            return;
        }
        limpiar();
        cargarProductos(); // refresca el stock
        cargarIngresos();
    }

    private void limpiar() {
        cmbProductoIngreso.setValue(null);
        spnCantidadIngreso.getValueFactory().setValue(1);
        txtProveedor.clear();
        lblStockActual.setText("-");
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        new Alert(tipo, mensaje).showAndWait();
    }
}