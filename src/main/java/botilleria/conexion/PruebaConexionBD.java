package botilleria.conexion;

import botilleria.dao.ProductoDAO;
import botilleria.model.Producto;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexionBD {
    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion()){
            System.out.println("Conexión Exitosa a MySQL");
        }catch (SQLException e){
            System.out.printf("Error de Conexión: " + e.getMessage());
        }
    }
}
