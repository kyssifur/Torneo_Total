package controller;

import model.tenisdemesa.TorneosIndividual;
import persistencia.tenisdemesa.CriterioBusqueda;
import persistencia.tenisdemesa.MapeadorTorneoTT;
import persistencia.tenisdemesa.RepositorioTorneoTT;
import persistencia.tenisdemesa.ResumenTorneo;

import java.util.List;

/**
 * Guardar, abrir, buscar y eliminar torneos. El torneo en pantalla lo mantiene
 * {@link TenisDeMesaController}.
 */
public class ArchivoTorneoController {
    private final TenisDeMesaController torneos;
    private final RepositorioTorneoTT repositorio;
    private String huellaGuardada;

    public ArchivoTorneoController(TenisDeMesaController torneos, RepositorioTorneoTT repositorio) {
        this.torneos = torneos;
        this.repositorio = repositorio;
    }

    public void nuevo(String nombre) {
        torneos.nuevoTorneo(nombre);
        huellaGuardada = null;
    }

    /** Crea el torneo la primera vez y lo actualiza en adelante. */
    public int guardar() {
        TorneosIndividual actual = torneos.getContenedor();
        if (estaEnDisco()) repositorio.actualizar(actual);
        else repositorio.crear(actual);
        huellaGuardada = MapeadorTorneoTT.huella(actual);
        return actual.getIdTorneo();
    }

    /** Si la carga falla, el torneo en pantalla no cambia. */
    public void abrir(int id) {
        TorneosIndividual cargado = repositorio.cargar(id);
        torneos.abrirTorneo(cargado);
        huellaGuardada = MapeadorTorneoTT.huella(cargado);
    }

    /** Si es el torneo en pantalla, se conserva en memoria como torneo sin guardar. */
    public void eliminar(int id) {
        repositorio.eliminar(id);
        TorneosIndividual actual = torneos.getContenedor();   // null si aún no hay torneo en pantalla
        if (actual != null && actual.getIdTorneo() == id) {
            actual.setIdTorneo(TorneosIndividual.SIN_GUARDAR);
            huellaGuardada = null;
        }
    }

    public List<ResumenTorneo> buscar(CriterioBusqueda criterio, String texto) {
        return repositorio.buscar(criterio, texto);
    }

    public List<String> getAdvertencias() {
        return repositorio.getAdvertencias();
    }

    /** Un torneo nuevo y todavía sin jugadores no tiene nada que perder. */
    public boolean hayCambiosSinGuardar() {
        if (torneos.getContenedor() == null) return false;
        if (!estaEnDisco() && torneos.getTorneo().getJugadores().isEmpty()) return false;
        return !MapeadorTorneoTT.huella(torneos.getContenedor()).equals(huellaGuardada);
    }

    private boolean estaEnDisco() {
        return torneos.getContenedor() != null
            && torneos.getContenedor().getIdTorneo() != TorneosIndividual.SIN_GUARDAR;
    }
}
