package botilleria.model;

public class BebidaSinAlcohol extends Producto {

    @Override
    public String getTipo() {
        return "BEBIDA";
    }

    @Override
    public double getPorcentajeDescuento() {
        if (getVolumenMl() >=2000 ) {
            return 0.15;
        } else if (getVolumenMl() >=1500 ) {
            return 0.10;
        } else {
            return 0.0;
        }
    }

    @Override
    public boolean requiereMayoriaEdad() {
        return false;
    }

    @Override
    public String getDescripcion() {return super.getDescripcion() + " (" + getVolumenMl() + " ml)";
    }

}