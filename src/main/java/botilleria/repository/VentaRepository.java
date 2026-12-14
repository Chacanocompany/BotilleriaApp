package botilleria.repository;

import botilleria.dao.VentaDAO;
import botilleria.exception.DatosInvalidosException;
import botilleria.exception.StockInsuficienteException;
import botilleria.model.Venta;

public class VentaRepository {

    private final VentaDAO dao;

    public VentaRepository(VentaDAO dao) {
        this.dao = dao;
    }

    public void registrar(Venta venta) throws StockInsuficienteException {
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new DatosInvalidosException("La venta no tiene productos.");
        }
        dao.registrar(venta);
    }
}
