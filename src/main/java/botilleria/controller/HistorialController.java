package botilleria.controller;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class HistorialController {

    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private Button btnFiltrarHistorial;
    @FXML private Button btnLimpiarFiltro;

    @FXML private TableView<?> tblVentas;
    @FXML private TableColumn<?, ?> colVentaNumero;
    @FXML private TableColumn<?, ?> colVentaFecha;
    @FXML private TableColumn<?, ?> colVentaItems;
    @FXML private TableColumn<?, ?> colVentaTotal;

    @FXML private TableView<?> tblDetalleVenta;
    @FXML private TableColumn<?, ?> colDetalleProducto;
    @FXML private TableColumn<?, ?> colDetallePrecio;
    @FXML private TableColumn<?, ?> colDetalleCantidad;
    @FXML private TableColumn<?, ?> colDetalleSubtotal;

    @FXML private Label lblTotalPeriodo;

    @FXML
    public void initialize() {
        btnFiltrarHistorial.setOnAction(e -> filtrarHistorial());
        btnLimpiarFiltro.setOnAction(e -> limpiarFiltro());

        tblVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarDetalleVenta(newVal);
            }
        });
    }

    private void filtrarHistorial() {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        // TODO: consultar ventas filtradas por fecha y actualizar tblVentas y lblTotalPeriodo
    }

    private void limpiarFiltro() {
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        // TODO: recargar todas las ventas en tblVentas y actualizar lblTotalPeriodo
    }

    private void cargarDetalleVenta(Object ventaSeleccionada) {
        // TODO: cargar los ítems de la venta seleccionada en tblDetalleVenta
    }
}
