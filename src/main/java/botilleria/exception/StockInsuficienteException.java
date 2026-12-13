package botilleria.exception;

// Checked: obliga a quien intenta vender a manejar el caso
public class StockInsuficienteException extends Exception {

    private final int disponible;
    private final int solicitado;

    public StockInsuficienteException(String nombreProducto, int disponible, int solicitado) {
        super("Stock insuficiente de \"" + nombreProducto + "\". Disponible: "
                + disponible + ", solicitado: " + solicitado);
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public int getDisponible() {
        return disponible;
    }

    public int getSolicitado() {
        return solicitado;
    }
}