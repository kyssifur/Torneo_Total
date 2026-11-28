package controller;

import model.tenisdemesa.CuadroEliminatorio;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.TorneoTenisDeMesa;
import model.tenisdemesa.TorneosIndividual;

import java.util.Random;

public class TenisDeMesaController {

    public enum Fase {
        REGISTRO("Registro de jugadores"),
        GRUPOS("Fase de grupos"),
        ELIMINATORIAS("Eliminación directa"),
        FINALIZADO("Torneo finalizado");

        private final String etiqueta;

        Fase(String etiqueta) { this.etiqueta = etiqueta; }

        public String getEtiqueta() { return etiqueta; }
    }

    private final Random azar;
    private TorneosIndividual contenedor;
    private TorneoTenisDeMesa torneo;
    private int numeroTorneo = 0;

    public TenisDeMesaController() {
        this(new Random());
    }

    public TenisDeMesaController(Random azar) {
        this.azar = azar;
    }

    public void nuevoTorneo(String nombre) {
        contenedor = new TorneosIndividual(++numeroTorneo);
        torneo = contenedor.crearTorneo(nombre);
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

    public Fase getFase() {
        if (torneo.getCampeon() != null) return Fase.FINALIZADO;
        if (torneo.hayLlaves()) return Fase.ELIMINATORIAS;
        if (!torneo.getGrupos().isEmpty()) return Fase.GRUPOS;
        return Fase.REGISTRO;
    }

    public TorneoTenisDeMesa getTorneo() { return torneo; }

    public TorneosIndividual getContenedor() { return contenedor; }
}