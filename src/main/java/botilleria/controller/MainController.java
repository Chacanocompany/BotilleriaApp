    package botilleria.controller;

    import java.io.IOException;
    import javafx.application.Platform;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Parent;
    import javafx.scene.control.Alert;
    import javafx.scene.control.Button;
    import javafx.scene.layout.StackPane;

    public class MainController {

        @FXML private StackPane contenedor;
        @FXML private Button btnVenta;
        @FXML private Button btnInventario;
        //@FXML private Button btnIngreso;
        @FXML private Button btnHistorial;
        @FXML private Button btnSalir;

        @FXML
        public void initialize() {
            btnVenta.setOnAction(e -> mostrar("/view/venta.fxml"));
            btnInventario.setOnAction(e -> mostrar("/view/inventario.fxml"));
    //        btnIngreso.setOnAction(e -> mostrar("/view/ingreso.fxml"));
            btnHistorial.setOnAction(e -> mostrar("/view/historial.fxml"));
            btnSalir.setOnAction(e -> Platform.exit());

            //mostrar("/view/main.fxml"); // vista inicial
        }

        private void mostrar(String ruta) {
            try {
                Parent vista = FXMLLoader.load(getClass().getResource(ruta));
                contenedor.getChildren().setAll(vista);
            } catch (IOException | NullPointerException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "No se pudo cargar la vista " + ruta + ": " + ex.getMessage()).showAndWait();
            }
        }
    }