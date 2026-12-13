package botilleria.repository;

import botilleria.dao.ProductoDAO;
import botilleria.exception.RepositorioException;
import botilleria.model.Producto;

import java.util.List;

public class ProductoRepository {
    private final ProductoDAO dao;

    public ProductoRepository(ProductoDAO dao) {
        this.dao = dao;
    }

    public List<Producto> listar() {
        return dao.listar();
    }

    public void guardar(Producto p) throws RepositorioException {
        if (!dao.insertar(p)) {
            throw new RepositorioException("No se pudo guardar el producto");
        }
    }

    public void actualizar(Producto p) throws RepositorioException {
        if (!dao.actualizar(p)) {
            throw new RepositorioException("No se pudo actualizar el producto");
        }
    }

    public void eliminar(int idProducto) throws RepositorioException {
        if (!dao.eliminar(idProducto)) {
            throw new RepositorioException("No se pudo eliminar el producto");
        }
    }
}
