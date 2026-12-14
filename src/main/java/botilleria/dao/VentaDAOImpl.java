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
import botilleria.model.BebidaAlcoholica;
import botilleria.model.BebidaSinAlcohol;
import botilleria.model.Producto;
import java.util.ArrayList;
import java.util.List;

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
    private static final String SQL_LISTAR =
            "SELECT v.id_venta, v.fecha, v.medio_pago, d.cantidad, d.precio_unitario, "
                    + "p.id_producto, p.codigo, p.nombre, p.tipo, p.grado_alcoholico, p.volumen_ml "
                    + "FROM venta v "
                    + "JOIN detalle_venta d ON d.id_venta = v.id_venta "
                    + "JOIN producto p ON p.id_producto = d.id_producto "
                    + "ORDER BY v.id_venta DESC, d.id_detalle_venta";

    @Override
    public List<Venta> listar() {
        List<Venta> ventas = new ArrayList<>();
        Venta actual = null;

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idVenta = rs.getInt("id_venta");
                if (actual == null || actual.getId() != idVenta) {
                    actual = new Venta(rs.getTimestamp("fecha").toLocalDateTime(), new ArrayList<>());
                    actual.setId(idVenta);
                    actual.setMedioPago(rs.getString("medio_pago"));
                    ventas.add(actual);
                }

                Producto p;
                if (rs.getString("tipo").equals("ALCOHOL")) {
                    BebidaAlcoholica alcohol = new BebidaAlcoholica();
                    alcohol.setGradoAlcoholico(rs.getDouble("grado_alcoholico"));
                    p = alcohol;
                } else {
                    p = new BebidaSinAlcohol();
                }
                p.setIdProducto(rs.getInt("id_producto"));
                p.setCodigo(rs.getString("codigo"));
                p.setNombre(rs.getString("nombre"));
                p.setVolumenMl(rs.getInt("volumen_ml"));
                p.setPrecioVenta(rs.getInt("precio_unitario"));

                actual.getDetalles().add(new DetalleVenta(p, rs.getInt("cantidad")));
            }
        } catch (SQLException e) {
            throw new RepositorioException("No se pudo cargar el historial de ventas", e);
        }
        return ventas;
    }

}
