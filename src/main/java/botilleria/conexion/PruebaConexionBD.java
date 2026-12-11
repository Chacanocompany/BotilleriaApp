package botilleria.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {
    public static void main(String[] args) {
        try (Connection con = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión exitosa a: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}
