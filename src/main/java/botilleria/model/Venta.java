package botilleria.model;

import java.time.LocalDateTime;
import java.util.List;

public class Venta {

    private int id;
    private LocalDateTime fecha;
    private List<DetalleVenta> detalles;
    private String medioPago = "EFECTIVO";

    public Venta(LocalDateTime fecha, List<DetalleVenta> detalles) {
        this.fecha = fecha;
        this.detalles = detalles;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago;
    }

    public int getTotal() {
        int total = 0;
        for (DetalleVenta d : this.detalles) {
            total += d.getTotalLinea();
        }
        return total;
    }
}
