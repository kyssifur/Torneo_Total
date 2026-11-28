package persistencia;

/**
 * Contrato que cumple cualquier clase que guarde y cargue los datos de un deporte.
 * CODIGO COMPARTIDO: acordar con el equipo antes de modificarlo.
 *
 * Cada deporte escribe su propia implementacion (por ejemplo RepositorioFutbolArchivo).
 * Si mas adelante se cambia a base de datos, solo se agrega otra implementacion.
 */
public interface Repositorio {

    /** Guarda en disco el estado actual del deporte. */
    void guardar();

    /**
     * Carga desde disco el estado guardado.
     * Si todavia no hay datos guardados, no hace nada (la aplicacion arranca vacia).
     */
    void cargar();
}