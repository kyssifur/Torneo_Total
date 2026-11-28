package persistencia;

/**
 * Error al guardar o cargar datos (archivo danado, sin permisos, dato invalido...).
 * Es una excepcion no comprobada, igual que las demas del modelo, para que la vista
 * pueda mostrar su mensaje con un aviso sin obligar a poner try/catch en todos lados.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}