package botilleria.conexion;

import botilleria.dao.ProductoDAO;
import botilleria.model.Producto;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {
    public static void main(String[] args) {
        ProductoDAO dao = new ProductoDAO();
        for (Producto p : dao.listar()) {
            System.out.println(p.getClass().getSimpleName() + " | "
                    + p.getDescripcion() + " | $" + p.getPrecioVenta()
                    + " → $" + p.getPrecioFinal()
                    + " | carnet: " + p.requiereMayoriaEdad());
        }
    }
}
