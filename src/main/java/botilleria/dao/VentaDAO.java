package botilleria.dao;

import botilleria.exception.StockInsuficienteException;
import botilleria.model.Venta;

public interface VentaDAO {
    void registrar(Venta venta) throws StockInsuficienteException;
}
