package botilleria.controller;

import java.util.Optional;

import botilleria.exception.RepositorioException;
import botilleria.model.BebidaAlcoholica;
import botilleria.model.BebidaSinAlcohol;
import botilleria.model.Categoria;

import botilleria.model.Producto;

import botilleria.repository.CategoriaRepository;
import botilleria.repository.ProductoRepository;
import botilleria.repository.Repositorios;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class InventarioController {

    @FXML private TextField txtBuscar;
    @FXML private Button btnBuscar;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, Integer> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private Button btnAgregar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    private final ProductoRepository productoRepo = Repositorios.producto();
    private final CategoriaRepository categoriaRepo = Repositorios.categoria();
    private final ObservableList<Producto> productos = FXCollections.observableArrayList();
    private FilteredList<Producto> filtrados;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdProducto()).asObject());
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCategoria()));
        colPrecio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPrecioVenta()).asObject());
        colStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStock()).asObject());

        // Filtro en vivo: la lista se filtra mientras se escribe
        filtrados = new FilteredList<>(productos, p -> true);
        SortedList<Producto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tblProductos.comparatorProperty());
        tblProductos.setItems(ordenados);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> aplicarFiltro());
        btnBuscar.setOnAction(e -> aplicarFiltro());

        cmbCategoria.setItems(FXCollections.observableArrayList(categoriaRepo.listar()));

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, p) -> {
            if (p != null) {
                mostrarEnFormulario(p);
            }
        });

        btnAgregar.setOnAction(e -> agregar());
        btnActualizar.setOnAction(e -> actualizar());
        btnEliminar.setOnAction(e -> eliminar());
        btnLimpiar.setOnAction(e -> limpiar());

        recargar();
    }

    private void recargar() {
        productos.setAll(productoRepo.listar());
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        filtrados.setPredicate(p -> texto.isEmpty() || p.getNombre().toLowerCase().contains(texto));
    }

    private void mostrarEnFormulario(Producto p) {
        txtId.setText(String.valueOf(p.getIdProducto()));
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecioVenta()));
        txtStock.setText(String.valueOf(p.getStock()));
        for (Categoria c : cmbCategoria.getItems()) {
            if (c.getId() == p.getIdCategoria()) {
                cmbCategoria.setValue(c);
                break;
            }
        }
    }

    private void agregar() {
        Producto nuevo = leerFormulario(0);
        if (nuevo == null) {
            return;
        }
        try {
            productoRepo.guardar(nuevo);
        } catch (RepositorioException ex) {
            alerta(Alert.AlertType.ERROR, ex.getMessage());
            return;
        }
        recargar();
        limpiar();
    }

    private void actualizar() {
        if (txtId.getText().isBlank()) {
            alerta(Alert.AlertType.WARNING, "Seleccione un producto de la tabla.");
            return;
        }
        Producto modificado = leerFormulario(Integer.parseInt(txtId.getText()));
        if (modificado == null) {
            return;
        }
        try {
            productoRepo.actualizar(modificado);
        } catch (RepositorioException ex) {
            alerta(Alert.AlertType.ERROR, ex.getMessage());
            return;
        }
        recargar();
        limpiar();
    }

    private void eliminar() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un producto de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar \"" + seleccionado.getNombre() + "\"?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            productoRepo.eliminar(seleccionado.getIdProducto());
        } catch (RepositorioException ex) {
            alerta(Alert.AlertType.ERROR, ex.getMessage());
            return;
        }
        recargar();
        limpiar();
    }

    private void limpiar() {
        txtId.clear();
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        cmbCategoria.setValue(null);
        tblProductos.getSelectionModel().clearSelection();
    }

    // Valida el formulario y construye el producto; devuelve null si algo está mal
    private Producto leerFormulario(int id) {
        String nombre = txtNombre.getText().trim();
        Categoria categoria = cmbCategoria.getValue();
        if (nombre.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Ingrese el nombre del producto.");
            return null;
        }
        if (categoria == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione una categoría.");
            return null;
        }
        int precio;
        int stock;
        try {
            precio = Integer.parseInt(txtPrecio.getText().trim());
            stock = Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException ex) {
            alerta(Alert.AlertType.WARNING, "Precio y stock deben ser números enteros.");
            return null;
        }
        if (precio <= 0) {
            alerta(Alert.AlertType.WARNING, "El precio debe ser mayor a 0.");
            return null;
        }
        if (stock < 0) {
            alerta(Alert.AlertType.WARNING, "El stock no puede ser negativo.");
            return null;
        }
        return construirProducto(id, nombre, precio, stock, categoria);
    }

    // Cada categoría crea su subtipo de Producto
    private Producto construirProducto(int id, String nombre, int precio, int stock, Categoria categoria) {
        Producto p;
        String cat = categoria.getNombre();
        if (cat.equals("Cerveza") || cat.equals("Vino") || cat.equals("Destilado")) {
            p = new BebidaAlcoholica();
        } else {
            p = new BebidaSinAlcohol();
        }
        p.setIdProducto(id);
        p.setNombre(nombre);
        p.setPrecioVenta(precio);
        p.setStock(stock);
        p.setIdCategoria(categoria.getId());
        p.setNombreCategoria(categoria.getNombre());
        return p;
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        new Alert(tipo, mensaje).showAndWait();
    }
}