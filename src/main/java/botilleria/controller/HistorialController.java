package botilleria.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import botilleria.exception.RepositorioException;
import botilleria.model.DetalleVenta;
import botilleria.model.Venta;
import botilleria.repository.Repositorios;
import botilleria.repository.VentaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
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

    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, Integer> colVentaNumero;
    @FXML private TableColumn<Venta, String> colVentaFecha;
    @FXML private TableColumn<Venta, Integer> colVentaItems;
    @FXML private TableColumn<Venta, Integer> colVentaTotal;

    @FXML private TableView<DetalleVenta> tblDetalleVenta;
    @FXML private TableColumn<DetalleVenta, String> colDetalleProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colDetallePrecio;
    @FXML private TableColumn<DetalleVenta, Integer> colDetalleCantidad;
    @FXML private TableColumn<DetalleVenta, Integer> colDetalleSubtotal;

    @FXML private Label lblTotalPeriodo;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final VentaRepository ventaRepo = Repositorios.venta();
    private List<Venta> todas = new ArrayList<>();

    @FXML
    public void initialize() {
        colVentaNumero.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colVentaFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FORMATO_FECHA)));
        colVentaItems.setCellValueFactory(c -> new SimpleIntegerProperty(contarUnidades(c.getValue())).asObject());
        colVentaTotal.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotal()).asObject());

        colDetalleProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colDetallePrecio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPrecioUnitario()).asObject());
        colDetalleCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colDetalleSubtotal.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalLinea()).asObject());

        btnFiltrarHistorial.setOnAction(e -> filtrarHistorial());
        btnLimpiarFiltro.setOnAction(e -> limpiarFiltro());

        tblVentas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, venta) -> {
            if (venta != null) {
                tblDetalleVenta.setItems(FXCollections.observableArrayList(venta.getDetalles()));
            } else {
                tblDetalleVenta.getItems().clear();
            }
        });

        cargarVentas();
    }


    private void cargarVentas() {
        try {
            todas = ventaRepo.listar();
        } catch (RepositorioException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            todas = new ArrayList<>();
        }
        mostrar(todas);
    }

    private void filtrarHistorial() {
        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            new Alert(Alert.AlertType.WARNING, "La fecha \"Desde\" no puede ser posterior a \"Hasta\".").showAndWait();
            return;
        }
        List<Venta> filtradas = new ArrayList<>();
        for (Venta v : todas) {
            LocalDate dia = v.getFecha().toLocalDate();
            boolean despuesDeDesde = desde == null || !dia.isBefore(desde);
            boolean antesDeHasta = hasta == null || !dia.isAfter(hasta);
            if (despuesDeDesde && antesDeHasta) {
                filtradas.add(v);
            }
        }
        mostrar(filtradas);
    }

    private void limpiarFiltro() {
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        cargarVentas();
    }

    private void mostrar(List<Venta> ventas) {
        tblVentas.setItems(FXCollections.observableArrayList(ventas));
        tblDetalleVenta.getItems().clear();
        int total = 0;
        for (Venta v : ventas) {
            total += v.getTotal();
        }
        lblTotalPeriodo.setText("Total del período: $" + total);
    }

    private int contarUnidades(Venta venta) {
        int unidades = 0;
        for (DetalleVenta d : venta.getDetalles()) {
            unidades += d.getCantidad();
        }
        return unidades;
    }
}