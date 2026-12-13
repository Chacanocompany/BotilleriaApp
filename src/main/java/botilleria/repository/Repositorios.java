package botilleria.repository;

import botilleria.dao.CategoriaDAOImpl;
import botilleria.dao.ProductoDAOImpl;

public class Repositorios {

    private static final ProductoRepository PRODUCTO =
            new ProductoRepository(new ProductoDAOImpl());

    private static final CategoriaRepository CATEGORIA =
            new CategoriaRepository(new CategoriaDAOImpl());

    public static ProductoRepository producto() {
        return PRODUCTO;
    }

    public static CategoriaRepository categoria() {
        return CATEGORIA;
    }
}
