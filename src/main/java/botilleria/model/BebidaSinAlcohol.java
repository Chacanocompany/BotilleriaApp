package botilleria.model;

public class BebidaSinAlcohol extends Producto {

    private boolean altoEnAzucar;

    @Override
    public String getTipo() {
        return "BEBIDA";
    }

    @Override
    public double getTasaImpuestoAdicional() {
        return altoEnAzucar ? 0.18 : 0.10;
    }

    @Override
    public boolean requiereMayoriaEdad() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + (altoEnAzucar ? " [ALTO EN AZÚCAR]" : "");
    }

    public boolean isAltoEnAzucar() { return altoEnAzucar; }
    public void setAltoEnAzucar(boolean altoEnAzucar) { this.altoEnAzucar = altoEnAzucar; }
}