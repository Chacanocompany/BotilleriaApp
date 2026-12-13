package botilleria.controller;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import botilleria.model.DetalleVenta;
import botilleria.model.Venta;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

public class BoletaController {

    @FXML private Label lblNumero;
    @FXML private Label lblFecha;
    @FXML private TableView<DetalleVenta> tblBoleta;
    @FXML private TableColumn<DetalleVenta, String> colBoletaProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colBoletaPrecio;
    @FXML private TableColumn<DetalleVenta, Integer> colBoletaCantidad;
    @FXML private TableColumn<DetalleVenta, Integer> colBoletaSubtotal;
    @FXML private Label lblSubtotalBoleta;
    @FXML private Label lblDescuentoBoleta;
    @FXML private Label lblTotalBoleta;
    @FXML private Button btnCerrar;

    private final NumberFormat clp = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML
    public void initialize() {
        colBoletaProducto.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colBoletaPrecio.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getPrecioUnitario()).asObject());
        colBoletaCantidad.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colBoletaSubtotal.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getSubtotal()).asObject());

        btnCerrar.setOnAction(e -> ((Stage) btnCerrar.getScene().getWindow()).close());
    }

    // Transferencia de datos desde VentaController
    public void setVenta(Venta venta) {
        lblNumero.setText("N° " + venta.getId());
        lblFecha.setText("Fecha: " + venta.getFecha().format(formatoFecha));
        tblBoleta.setItems(FXCollections.observableArrayList(venta.getDetalles()));

        int subtotal = 0;
        int descuento = 0;
        for (DetalleVenta d : venta.getDetalles()) {
            subtotal += d.getSubtotal();
            descuento += d.getDescuento();
        }
        lblSubtotalBoleta.setText("Subtotal: $" + clp.format(subtotal));
        lblDescuentoBoleta.setText("Descuento: $" + clp.format(descuento));
        lblTotalBoleta.setText("Total: $" + clp.format(subtotal - descuento));
    }
}
