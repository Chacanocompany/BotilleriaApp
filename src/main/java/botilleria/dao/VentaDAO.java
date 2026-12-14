package botilleria.dao;

import botilleria.exception.StockInsuficienteException;
import botilleria.model.Venta;
import java.util.List;

public interface VentaDAO {
    void registrar(Venta venta) throws StockInsuficienteException;
    List<Venta> listar();
}
