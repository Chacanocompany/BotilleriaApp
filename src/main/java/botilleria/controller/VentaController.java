package botilleria.controller;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Locale;

import botilleria.exception.StockInsuficienteException;
import botilleria.model.DetalleVenta;
import botilleria.model.Producto;
import botilleria.model.Venta;
import botilleria.repository.ProductoRepository;
import botilleria.repository.Repositorios;
import botilleria.repository.VentaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class VentaController {

    @FXML private ComboBox<Producto> cmbProductoVenta;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private Button btnAgregarCarrito;
    @FXML private TableView<DetalleVenta> tblCarrito;
    @FXML private TableColumn<DetalleVenta, String> colCarritoProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCarritoPrecio;
    @FXML private TableColumn<DetalleVenta, Integer> colCarritoCantidad;
    @FXML private TableColumn<DetalleVenta, Integer> colCarritoSubtotal;
    @FXML private Button btnQuitarCarrito;
    @FXML private Button btnVaciarCarrito;
    @FXML private Label lblSubtotal;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotal;
    @FXML private Button btnFinalizarVenta;

    private final ProductoRepository productoRepo = Repositorios.producto();
    private final VentaRepository ventaRepo = Repositorios.venta();
    private final ObservableList<DetalleVenta> carrito = FXCollections.observableArrayList();
    private final NumberFormat clp = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));

        colCarritoProducto.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colCarritoPrecio.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getProducto().getPrecioVenta()).asObject());
        colCarritoCantidad.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colCarritoSubtotal.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getSubtotal()).asObject());
        tblCarrito.setItems(carrito);

        cargarProductos();

        btnAgregarCarrito.setOnAction(e -> agregarAlCarrito());
        btnQuitarCarrito.setOnAction(e -> quitarSeleccionado());
        btnVaciarCarrito.setOnAction(e -> {
            carrito.clear();
            actualizarTotales();
        });
        btnFinalizarVenta.setOnAction(e -> finalizarVenta());

        actualizarTotales();
    }

    private void cargarProductos() {
        cmbProductoVenta.setItems(FXCollections.observableArrayList(productoRepo.listar()));
    }

    private void agregarAlCarrito() {
        Producto producto = cmbProductoVenta.getValue();
        if (producto == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un producto.");
            return;
        }

        // Si el producto ya está en el carrito, se suma a esa fila
        int indice = -1;
        int cantidadActual = 0;
        for (int i = 0; i < carrito.size(); i++) {
            if (carrito.get(i).getProducto().getIdProducto() == producto.getIdProducto()) {
                indice = i;
                cantidadActual = carrito.get(i).getCantidad();
                break;
            }
        }

        int nuevaCantidad = cantidadActual + spnCantidad.getValue();
        if (nuevaCantidad > producto.getStock()) {
            alerta(Alert.AlertType.WARNING,
                    "Stock insuficiente. Disponible: " + producto.getStock()
                            + ", en el carrito: " + cantidadActual);
            return;
        }

        DetalleVenta detalle = new DetalleVenta(producto, nuevaCantidad);
        if (indice >= 0) {
            carrito.set(indice, detalle);
        } else {
            carrito.add(detalle);
        }
        actualizarTotales();
    }

    private void quitarSeleccionado() {
        DetalleVenta seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione una fila del carrito.");
            return;
        }
        carrito.remove(seleccionado);
        actualizarTotales();
    }

    private void actualizarTotales() {
        int subtotal = 0;
        int descuento = 0;
        for (DetalleVenta d : carrito) {
            subtotal += d.getSubtotal();
            descuento += d.getDescuento(); // polimorfismo: cada subtipo calcula distinto
        }
        lblSubtotal.setText("Subtotal: $" + clp.format(subtotal));
        lblDescuento.setText("Descuento: $" + clp.format(descuento));
        lblTotal.setText("Total: $" + clp.format(subtotal - descuento));
    }

    private void finalizarVenta() {
        if (carrito.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "El carrito está vacío.");
            return;
        }
        Venta venta = new Venta(LocalDateTime.now(), new ArrayList<>(carrito));
        try {
            ventaRepo.registrar(venta);
        } catch (StockInsuficienteException ex) {
            alerta(Alert.AlertType.ERROR, ex.getMessage());
            return;
        }
        abrirBoleta(venta);
        carrito.clear();
        actualizarTotales();
        cargarProductos(); // refresca el stock
    }

    // Vista secundaria: ventana modal que recibe la venta
    private void abrirBoleta(Venta venta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/boleta.fxml"));
            Parent raiz = loader.load();
            BoletaController boleta = loader.getController();
            boleta.setVenta(venta);

            Stage ventana = new Stage();
            ventana.setTitle("Boleta");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();
        } catch (IOException ex) {
            alerta(Alert.AlertType.ERROR, "No se pudo abrir la boleta: " + ex.getMessage());
        }
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        new Alert(tipo, mensaje).showAndWait();
    }
}