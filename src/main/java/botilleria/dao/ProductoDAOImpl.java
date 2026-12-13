package botilleria.dao;

import botilleria.conexion.ConexionBD;
import botilleria.model.BebidaAlcoholica;
import botilleria.model.BebidaSinAlcohol;
import botilleria.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_producto, p.codigo, p.nombre, p.id_categoria, c.nombre AS categoria, "
                    + "p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, p.activo, "
                    + "p.tipo, p.grado_alcoholico, p.volumen_ml "
                    + "FROM producto p JOIN categoria c ON c.id_categoria = p.id_categoria ";

    @Override
    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.activo = TRUE ORDER BY p.nombre";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearProductoDesdeFila(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Producto buscarPorCodigo(String codigo) {
        String sql = SELECT_BASE + "WHERE p.codigo = ? AND p.activo = TRUE";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearProductoDesdeFila(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar producto: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO producto (codigo, nombre, id_categoria, precio_compra, "
                + "precio_venta, stock, stock_minimo, tipo, grado_alcoholico, volumen_ml) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setInt(4, p.getPrecioCompra());
            ps.setInt(5, p.getPrecioVenta());
            ps.setInt(6, p.getStock());
            ps.setInt(7, p.getStockMinimo());
            ps.setString(8, p.getTipo());
            ps.setDouble(9, p.getGradoAlcoholico());
            ps.setInt(10, p.getVolumenMl());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizar(Producto p) {
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, id_categoria = ?, "
                + "precio_compra = ?, precio_venta = ?, stock = ?, stock_minimo = ?, "
                + "tipo = ?, grado_alcoholico = ?, volumen_ml = ? "
                + "WHERE id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setInt(4, p.getPrecioCompra());
            ps.setInt(5, p.getPrecioVenta());
            ps.setInt(6, p.getStock());
            ps.setInt(7, p.getStockMinimo());
            ps.setString(8, p.getTipo());
            ps.setDouble(9, p.getGradoAlcoholico());
            ps.setInt(10, p.getVolumenMl());
            ps.setInt(11, p.getIdProducto());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(int idProducto) {
        String sql = "UPDATE producto SET activo = FALSE WHERE id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }


    private Producto crearProductoDesdeFila(ResultSet rs) throws SQLException {
        Producto p;
        String tipo = rs.getString("tipo");


        if (tipo.equals("ALCOHOL")) {
            BebidaAlcoholica alcohol = new BebidaAlcoholica();
            alcohol.setGradoAlcoholico(rs.getDouble("grado_alcoholico"));
            p = alcohol;
        } else {
            BebidaSinAlcohol bebida = new BebidaSinAlcohol();
            p = bebida;
        }
        p.setVolumenMl(rs.getInt("volumen_ml"));
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("categoria"));
        p.setPrecioCompra(rs.getInt("precio_compra"));
        p.setPrecioVenta(rs.getInt("precio_venta"));
        p.setStock(rs.getInt("stock"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
}