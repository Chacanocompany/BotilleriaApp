package botilleria.model;

import botilleria.exception.DatosInvalidosException;

public abstract class Producto {

    private int idProducto;
    private String codigo;
    private String nombre;
    private int idCategoria;
    private String nombreCategoria;
    private int precioCompra;
    private int precioVenta;
    private int stock;
    private int stockMinimo;
    private boolean activo = true;
    private int volumenMl;

    public abstract String getTipo();

    public abstract boolean requiereMayoriaEdad();

    public abstract double getPorcentajeDescuento();

    public int getPrecioFinal() {
        return (int) Math.round(precioVenta - precioVenta * getPorcentajeDescuento());
    }

    public double getGradoAlcoholico() {
        return 0;
    }

    public String getDescripcion() {
        return codigo + " - " + nombre;
    }

    public boolean isStockBajo() {
        return stock <= stockMinimo;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public int getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(int precioCompra) {
        if (precioCompra <= 0) {
            throw new  DatosInvalidosException("El precio de compra debe ser mayor a 0.");
        }

        this.precioCompra = precioCompra;
    }

    public int getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(int precioVenta) { this.precioVenta = precioVenta; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        this.volumenMl = volumenMl;
    }

    @Override
    public String toString() {
        return getDescripcion();
    }
}

