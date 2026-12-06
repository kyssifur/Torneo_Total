package controller;

import model.tenisdemesa.CuadroEliminatorio;
import model.tenisdemesa.FaseTorneo;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.SetTT;
import model.tenisdemesa.TorneoTenisDeMesa;
import model.tenisdemesa.TorneosIndividual;

import java.util.List;
import java.util.Random;

public class TenisDeMesaController {

    private final Random azar;
    private TorneosIndividual contenedor;
    private TorneoTenisDeMesa torneo;

    public TenisDeMesaController() {
        this(new Random());
    }

    public TenisDeMesaController(Random azar) {
        this.azar = azar;
    }

    public void nuevoTorneo(String nombre) {
        contenedor = new TorneosIndividual(TorneosIndividual.SIN_GUARDAR);
        torneo = contenedor.crearTorneo(nombre);
    }

    public void abrirTorneo(TorneosIndividual guardado) {
        contenedor = guardado;
        torneo = guardado.getTorneoTenisDeMesa();
    }

    /** @throws IllegalStateException si faltan grupos, hay partidos de grupo pendientes o el sorteo ya se hizo. */
    public CuadroEliminatorio realizarSorteo() {
        torneo.crearLlaves(azar);
        return torneo.getCuadro();
    }

    /**
     * Registra el resultado con los puntos de cada set; los sets y el ganador se calculan solos.
     * @return true si este resultado definió al campeón del torneo.
     * @throws IllegalArgumentException si algún set o el partido no cumplen las reglas
     */
    public boolean registrarResultado(PartidoTT partido, List<SetTT> sets) {
        boolean habiaCampeon = torneo.getCampeon() != null;
        torneo.registrarResultado(partido, sets);
        boolean campeonNuevo = !habiaCampeon && torneo.getCampeon() != null;
        if (campeonNuevo) contenedor.finalizarTorneo();
        return campeonNuevo;
    }

    public FaseTorneo getFase() { return FaseTorneo.de(torneo); }

    public TorneoTenisDeMesa getTorneo() { return torneo; }

    public TorneosIndividual getContenedor() { return contenedor; }
}