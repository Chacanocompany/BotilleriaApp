package botilleria.dao;

import botilleria.model.Producto;
import java.util.List;

public interface ProductoDAO {

    List<Producto> listar();
    Producto buscarPorCodigo(String codigo);
    boolean insertar(Producto p);
    boolean actualizar(Producto p);
    boolean eliminar(int idProducto);
}
