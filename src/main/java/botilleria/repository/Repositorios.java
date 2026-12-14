package botilleria.repository;

import botilleria.dao.CategoriaDAOImpl;
import botilleria.dao.ProductoDAOImpl;
import botilleria.dao.VentaDAOImpl;

public class Repositorios {

    private static final ProductoRepository PRODUCTO =
            new ProductoRepository(new ProductoDAOImpl());

    private static final CategoriaRepository CATEGORIA =
            new CategoriaRepository(new CategoriaDAOImpl());

    private static final VentaRepository VENTA =
            new VentaRepository(new VentaDAOImpl());

    public static ProductoRepository producto() {
        return PRODUCTO;
    }

    public static CategoriaRepository categoria() {
        return CATEGORIA;
    }

    public static VentaRepository venta() {
        return VENTA;
    }
}
