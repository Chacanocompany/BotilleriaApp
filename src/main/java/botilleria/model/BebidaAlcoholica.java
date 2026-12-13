package botilleria.model;

public class BebidaAlcoholica extends Producto {

    private double gradoAlcoholico;

    @Override
    public String getTipo() {
        return "ALCOHOL";
    }

    @Override
    public double getPorcentajeDescuento() {
        if (this.gradoAlcoholico < 10) {
            return 0.05;
        } else if (this.gradoAlcoholico <= 20) {
            return 0.10;
        } else {
            return 0.0;
        }
    }

    @Override
    public boolean requiereMayoriaEdad() {
        return true;
    }

    @Override
    public String getDescripcion() {
        return super.getDescripcion() + " (" + gradoAlcoholico + "°)";
    }

    @Override
    public double getGradoAlcoholico() { return gradoAlcoholico; }

    public void setGradoAlcoholico(double gradoAlcoholico) { this.gradoAlcoholico = gradoAlcoholico; }

}