package persistencia.tenisdemesa;

import model.tenisdemesa.TorneosIndividual;
import persistencia.PersistenciaException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CRUD de torneos de tenis de mesa. Todas las operaciones lanzan
 * {@link persistencia.PersistenciaException} si fallan.
 */
public interface RepositorioTorneoTT {

    /** Guarda un torneo nuevo, le asigna un ID y lo devuelve. */
    int crear(TorneosIndividual contenedor);

    void actualizar(TorneosIndividual contenedor);

    TorneosIndividual cargar(int id);

    void eliminar(int id);

    /** Torneos guardados, del más reciente al más antiguo. */
    List<ResumenTorneo> listar();

    default List<ResumenTorneo> buscar(CriterioBusqueda criterio, String texto) {
        return listar().stream()
            .filter(t -> criterio.coincide(t, texto))
            .collect(Collectors.toList());
    }

    /** Problemas de los torneos que se omitieron en el último listado. */
    List<String> getAdvertencias();
}
