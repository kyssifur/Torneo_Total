package model.tenisdemesa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Torneo de Tenis de Mesa: fase de grupos (todos contra todos) + cuadro de eliminación directa.
 * UML: nombre, jugadores, grupos, llaves; registrarJugador(), crearGrupo(), crearLlaves().
 * Composición con Ranking y PartidoTT; agregación con JugadorTT.
 */
public class TorneoTenisDeMesa {
    public static final int MIN_JUGADORES = 4;
    public static final int TAMANO_GRUPO = 4;
    public static final int CLASIFICAN_POR_GRUPO = 2;

    private String nombre;
    private ArrayList<JugadorTT> jugadores;
    private ArrayList<ArrayList<JugadorTT>> grupos;
    private ArrayList<PartidoTT> partidosGrupo;
    private CuadroEliminatorio cuadro;
    private Ranking ranking;

    public TorneoTenisDeMesa(String nombre) {
        this.nombre = nombre;
        this.jugadores = new ArrayList<>();
        this.grupos = new ArrayList<>();
        this.partidosGrupo = new ArrayList<>();
        this.ranking = new Ranking();
    }

    public static TorneoTenisDeMesa restaurar(String nombre, List<JugadorTT> jugadores, List<List<JugadorTT>> grupos,
                                              List<PartidoTT> partidosGrupo, CuadroEliminatorio cuadro) {
        TorneoTenisDeMesa torneo = new TorneoTenisDeMesa(nombre);
        torneo.jugadores.addAll(jugadores);
        for (List<JugadorTT> grupo : grupos) torneo.grupos.add(new ArrayList<>(grupo));
        torneo.partidosGrupo.addAll(partidosGrupo);
        torneo.cuadro = cuadro;
        torneo.ranking.calcular(torneo.jugadores);
        return torneo;
    }

    // ------------------------------------------------------------------ jugadores
    public void registrarJugador(JugadorTT jugador) {
        if (!grupos.isEmpty()) {
            throw new IllegalStateException("No se pueden registrar jugadores: los grupos ya fueron creados.");
        }
        if (jugadores.contains(jugador)) {
            throw new IllegalArgumentException("Ya existe un jugador con el id " + jugador.getId());
        }
        jugadores.add(jugador);
    }

    // ------------------------------------------------------------------ grupos
    /** Crea los grupos por "serpiente" según nivelFuerza y genera los partidos todos contra todos. */
    public void crearGrupo() {
        if (jugadores.size() < MIN_JUGADORES) {
            throw new IllegalStateException("Se necesitan al menos " + MIN_JUGADORES + " jugadores.");
        }
        if (!grupos.isEmpty()) {
            throw new IllegalStateException("Los grupos ya fueron creados.");
        }
        int numGrupos = (int) Math.ceil(jugadores.size() / (double) TAMANO_GRUPO);

        ArrayList<JugadorTT> porFuerza = new ArrayList<>(jugadores);
        porFuerza.sort(Comparator.comparingInt(JugadorTT::getNivelFuerza).reversed());

        for (int g = 0; g < numGrupos; g++) grupos.add(new ArrayList<>());

        for (int i = 0; i < porFuerza.size(); i++) {
            int vuelta = i / numGrupos;
            int pos = i % numGrupos;
            int destino = (vuelta % 2 == 0) ? pos : numGrupos - 1 - pos;
            grupos.get(destino).add(porFuerza.get(i));
        }

        for (ArrayList<JugadorTT> grupo : grupos) {
            for (int i = 0; i < grupo.size(); i++) {
                for (int j = i + 1; j < grupo.size(); j++) {
                    partidosGrupo.add(new PartidoTT(grupo.get(i), grupo.get(j)));
                }
            }
        }
    }

    // ------------------------------------------------------------------ llaves
    public void crearLlaves() {
        crearLlaves(new Random());
    }

    public void crearLlaves(Random azar) {
        if (grupos.isEmpty()) {
            throw new IllegalStateException("Primero debe crear los grupos.");
        }
        if (cuadro != null) {
            throw new IllegalStateException("Las llaves ya fueron creadas.");
        }
        if (!partidosPendientesGrupo().isEmpty()) {
            throw new IllegalStateException("Aún hay partidos de grupo pendientes.");
        }
        cuadro = GeneradorLlaves.generar(clasificados(), azar);
    }

    public List<Clasificado> clasificados() {
        List<Clasificado> lista = new ArrayList<>();
        for (int g = 0; g < grupos.size(); g++) {
            List<JugadorTT> tabla = tablaGrupo(grupos.get(g));
            for (int pos = 0; pos < CLASIFICAN_POR_GRUPO && pos < tabla.size(); pos++) {
                lista.add(new Clasificado(tabla.get(pos), g, pos + 1));
            }
        }
        return lista;
    }

    // ------------------------------------------------------------------ resultados
    /**
     * Registra el resultado a partir de los puntos de cada set (los sets y el ganador se calculan solos)
     * y aplica puntos de ranking; si hay cuadro, hace avanzar a los ganadores.
     */
    public void registrarResultado(PartidoTT partido, List<SetTT> sets) {
        if (!partidosGrupo.contains(partido) && !getLlaves().contains(partido)) {
            throw new IllegalArgumentException("El partido no pertenece a este torneo.");
        }
        partido.registrarSets(sets);
        partido.registrarPuntos();
        ranking.calcular(jugadores);
        if (cuadro != null) cuadro.actualizar();
    }

    // ------------------------------------------------------------------ tablas
    /** Victorias del jugador en la fase de grupos. */
    public int victorias(JugadorTT j) {
        int v = 0;
        for (PartidoTT p : partidosGrupo) {
            if (p.estaJugado() && p.getGanador().equals(j)) v++;
        }
        return v;
    }

    /** Sets ganados menos sets perdidos en la fase de grupos. */
    public int diferenciaSets(JugadorTT j) {
        int d = 0;
        for (PartidoTT p : partidosGrupo) {
            if (!p.estaJugado()) continue;
            if (p.getJugadorA().equals(j)) d += p.getSetsA() - p.getSetsB();
            else if (p.getJugadorB().equals(j)) d += p.getSetsB() - p.getSetsA();
        }
        return d;
    }

    /** Puntos anotados menos puntos recibidos en la fase de grupos (solo partidos con detalle). */
    public int diferenciaPuntos(JugadorTT j) {
        int d = 0;
        for (PartidoTT p : partidosGrupo) {
            if (!p.estaJugado()) continue;
            if (p.getJugadorA().equals(j)) d += p.getPuntosA() - p.getPuntosB();
            else if (p.getJugadorB().equals(j)) d += p.getPuntosB() - p.getPuntosA();
        }
        return d;
    }

    /** Tabla de un grupo: victorias, diferencia de sets, diferencia de puntos y nivel de fuerza. */
    public List<JugadorTT> tablaGrupo(List<JugadorTT> grupo) {
        List<JugadorTT> tabla = new ArrayList<>(grupo);
        tabla.sort(Comparator
            .comparingInt(this::victorias).reversed()
            .thenComparing(Comparator.comparingInt(this::diferenciaSets).reversed())
            .thenComparing(Comparator.comparingInt(this::diferenciaPuntos).reversed())
            .thenComparing(Comparator.comparingInt(JugadorTT::getNivelFuerza).reversed()));
        return tabla;
    }

    // ------------------------------------------------------------------ consola
    public void mostrarGrupos() {
        if (grupos.isEmpty()) {
            System.out.println("(los grupos aún no fueron creados)");
            return;
        }
        for (int g = 0; g < grupos.size(); g++) {
            System.out.println("=== GRUPO " + (char) ('A' + g) + " ===");
            int pos = 1;
            for (JugadorTT j : tablaGrupo(grupos.get(g))) {
                System.out.printf("  %d. %-15s V:%d  Dif.sets:%+d  Dif.puntos:%+d  (fuerza %d)%n",
                    pos++, j.getNombre(), victorias(j), diferenciaSets(j), diferenciaPuntos(j), j.getNivelFuerza());
            }
        }
        System.out.println("--- Partidos de grupo ---");
        for (PartidoTT p : partidosGrupo) System.out.println("  " + p);
    }

    public void mostrarLlaves() {
        if (cuadro == null) {
            System.out.println("(las llaves aún no fueron creadas)");
            return;
        }
        System.out.println("--- Llaves (eliminación directa) ---");
        List<List<Cruce>> rondas = cuadro.getRondas();
        for (int r = 0; r < rondas.size(); r++) {
            System.out.println(cuadro.nombreRonda(r) + ":");
            for (Cruce c : rondas.get(r)) System.out.println("  " + c);
        }
        if (getCampeon() != null) {
            System.out.println("*** CAMPEÓN: " + getCampeon().getNombre() + " ***");
        }
    }

    public List<PartidoTT> partidosPendientesGrupo() {
        List<PartidoTT> res = new ArrayList<>();
        for (PartidoTT p : partidosGrupo) if (!p.estaJugado()) res.add(p);
        return res;
    }

    public List<PartidoTT> partidosPendientesLlaves() {
        return cuadro == null ? new ArrayList<>() : cuadro.partidosPendientes();
    }

    // ------------------------------------------------------------------ getters
    public String getNombre() { return nombre; }
    public ArrayList<JugadorTT> getJugadores() { return jugadores; }
    public ArrayList<ArrayList<JugadorTT>> getGrupos() { return grupos; }
    public ArrayList<PartidoTT> getPartidosGrupo() { return partidosGrupo; }
    public Ranking getRanking() { return ranking; }
    public CuadroEliminatorio getCuadro() { return cuadro; }
    public boolean hayLlaves() { return cuadro != null; }
    public List<PartidoTT> getLlaves() { return cuadro == null ? new ArrayList<>() : cuadro.partidos(); }
    public JugadorTT getCampeon() { return cuadro == null ? null : cuadro.getCampeon(); }
}