package botilleria.exception;

// Unchecked: se lanza desde los setters del modelo sin ensuciar cada llamada con try/catch
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
