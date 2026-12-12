package botilleria.model;

public class BebidaSinAlcohol extends Producto {

    private int volumenMl;


    @Override
    public String getTipo() {
        return "BEBIDA";
    }

    @Override
    public double getPorcentajeDescuento() {
        if (volumenMl >=2000 ) {
            return 0.15;
        } else if (volumenMl >=1500 ) {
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
    public String getDescripcion() {return super.getDescripcion() + " (" + volumenMl + " ml)";
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        this.volumenMl = volumenMl;
    }
}