package botilleria.model;

public class DetalleVenta {

    private Producto producto;
    private int cantidad;
    private int precioUnitario;

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecioVenta();
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public int getSubtotal() {
        return precioUnitario * cantidad;
    }

    public int getDescuento() {
        return (int) Math.round(getSubtotal() * producto.getPorcentajeDescuento());
    }

    public int getTotalLinea() {
        return getSubtotal() - getDescuento();
    }
}