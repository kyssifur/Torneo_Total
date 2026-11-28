package controller;

import model.tenisdemesa.CuadroEliminatorio;
import model.tenisdemesa.FaseTorneo;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.TorneoTenisDeMesa;
import model.tenisdemesa.TorneosIndividual;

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

    /** @return true si este resultado definió al campeón del torneo. */
    public boolean registrarResultado(PartidoTT partido, int setsA, int setsB) {
        boolean habiaCampeon = torneo.getCampeon() != null;
        torneo.registrarResultado(partido, setsA, setsB);
        boolean campeonNuevo = !habiaCampeon && torneo.getCampeon() != null;
        if (campeonNuevo) contenedor.finalizarTorneo();
        return campeonNuevo;
    }

    public FaseTorneo getFase() { return FaseTorneo.de(torneo); }

    public TorneoTenisDeMesa getTorneo() { return torneo; }

    public TorneosIndividual getContenedor() { return contenedor; }
}