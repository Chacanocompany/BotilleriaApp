package botilleria.repository;

import botilleria.dao.ProductoDAOImpl;

public class Repositorios {
    private static final ProductoRepository PRODUCTO =
            new ProductoRepository(new ProductoDAOImpl());

    public static ProductoRepository producto() {
        return PRODUCTO;
    }
}
