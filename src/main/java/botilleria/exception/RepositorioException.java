package botilleria.exception;

// Unchecked: envuelve los errores de SQL para que lleguen a la interfaz
public class RepositorioException extends RuntimeException {

    public RepositorioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}