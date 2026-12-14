package botilleria.dao;

import botilleria.conexion.ConexionBD;
import botilleria.exception.RepositorioException;
import botilleria.exception.StockInsuficienteException;
import botilleria.model.DetalleVenta;
import botilleria.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class VentaDAOImpl implements VentaDAO {

    private static final String SQL_VENTA =
            "INSERT INTO venta (fecha, total, medio_pago) VALUES (?, ?, ?)";
    private static final String SQL_DETALLE =
            "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_STOCK =
            "UPDATE producto SET stock = stock - ? WHERE id_producto = ? AND stock >= ?";

    @Override
    public void registrar(Venta venta) throws StockInsuficienteException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);


            int idVenta;
            try (PreparedStatement ps = con.prepareStatement(SQL_VENTA, Statement.RETURN_GENERATED_KEYS)) {
                ps.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
                ps.setInt(2, venta.getTotal());
                ps.setString(3, venta.getMedioPago());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idVenta = rs.getInt(1);
                }
            }


            try (PreparedStatement psStock = con.prepareStatement(SQL_STOCK);
                 PreparedStatement psDet = con.prepareStatement(SQL_DETALLE)) {

                for (DetalleVenta d : venta.getDetalles()) {
                    int idProducto = d.getProducto().getIdProducto();

                    psStock.setInt(1, d.getCantidad());
                    psStock.setInt(2, idProducto);
                    psStock.setInt(3, d.getCantidad());
                    if (psStock.executeUpdate() == 0) {
                        con.rollback();
                        throw new StockInsuficienteException(
                                d.getProducto().getNombre(), d.getProducto().getStock(), d.getCantidad());
                    }

                    psDet.setInt(1, idVenta);
                    psDet.setInt(2, idProducto);
                    psDet.setInt(3, d.getCantidad());
                    psDet.setInt(4, d.getPrecioUnitario());
                    psDet.setInt(5, d.getSubtotal());
                    psDet.executeUpdate();
                }
            }

            con.commit();
            venta.setId(idVenta);

        } catch (SQLException e) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ignorada) { }
            throw new RepositorioException("No se pudo registrar la venta", e);
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException ignorada) { }
        }
    }
}
