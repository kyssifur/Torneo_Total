package model.tenisdemesa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Partido de Tenis de Mesa al mejor de 5 sets (gana quien llegue a 3).
 * El resultado se registra con los puntos de cada set; los sets ganados y el ganador se calculan solos.
 * UML: jugadorA, jugadorB, setsA, setsB, ganador.
 */
public class PartidoTT {
    public static final int SETS_PARA_GANAR = 3;
    public static final int MAX_SETS = 2 * SETS_PARA_GANAR - 1;
    public static final int PUNTOS_VICTORIA = 3;
    public static final int PUNTOS_DERROTA = 1;

    private static int contador = 0;

    private final int idPartido;
    private JugadorTT jugadorA;
    private JugadorTT jugadorB;
    private int setsA;
    private int setsB;
    private final List<SetTT> sets = new ArrayList<>();   // vacía en partidos guardados solo con sets
    private JugadorTT ganador;
    private boolean puntosAplicados = false;

    public PartidoTT(JugadorTT jugadorA, JugadorTT jugadorB) {
        this(++contador, jugadorA, jugadorB);
    }

    private PartidoTT(int idPartido, JugadorTT jugadorA, JugadorTT jugadorB) {
        if (jugadorA.equals(jugadorB)) {
            throw new IllegalArgumentException("Un jugador no puede jugar contra sí mismo.");
        }
        this.idPartido = idPartido;
        this.jugadorA = jugadorA;
        this.jugadorB = jugadorB;
        contador = Math.max(contador, idPartido);
    }

    /**
     * Reconstruye un partido guardado sin volver a sumar puntos de ranking.
     * Si hay detalle de puntos se usa; si no (archivos antiguos) solo se conocen los sets.
     */
    public static PartidoTT restaurar(int idPartido, JugadorTT a, JugadorTT b,
                                      boolean jugado, int setsA, int setsB, List<SetTT> detalle) {
        PartidoTT partido = new PartidoTT(idPartido, a, b);
        if (jugado) {
            if (detalle != null && !detalle.isEmpty()) {
                partido.registrarSets(detalle);
                if (partido.setsA != setsA || partido.setsB != setsB) {
                    throw new IllegalArgumentException("Los sets guardados del partido " + idPartido
                        + " no coinciden con el detalle de puntos.");
                }
            } else {
                partido.registrarSoloSets(setsA, setsB);
            }
            partido.puntosAplicados = true;
        }
        return partido;
    }

    /**
     * Registra el resultado con los puntos de cada set, en orden. Valida cada set (11 puntos con
     * 2 de diferencia) y que el partido termine exactamente cuando alguien llega a 3 sets.
     * Los sets ganados y el ganador se calculan a partir de los puntos.
     */
    public void registrarSets(List<SetTT> jugados) {
        if (ganador != null) {
            throw new IllegalStateException("El partido ya tiene un resultado registrado.");
        }
        int a = 0, b = 0;
        for (int i = 0; i < jugados.size(); i++) {
            if (a == SETS_PARA_GANAR || b == SETS_PARA_GANAR) {
                throw new IllegalArgumentException("El set " + (i + 1)
                    + " sobra: el partido ya había terminado.");
            }
            if (jugados.get(i).ganaA()) a++; else b++;
        }
        if (a < SETS_PARA_GANAR && b < SETS_PARA_GANAR) {
            throw new IllegalArgumentException("El partido no ha terminado: un jugador debe ganar "
                + SETS_PARA_GANAR + " sets.");
        }
        this.sets.clear();
        this.sets.addAll(jugados);
        this.setsA = a;
        this.setsB = b;
        this.ganador = a > b ? jugadorA : jugadorB;
    }

    /** Solo para datos antiguos que no guardaron los puntos de cada set. */
    private void registrarSoloSets(int setsA, int setsB) {
        boolean valido = (setsA == SETS_PARA_GANAR && setsB >= 0 && setsB < SETS_PARA_GANAR)
                      || (setsB == SETS_PARA_GANAR && setsA >= 0 && setsA < SETS_PARA_GANAR);
        if (!valido) {
            throw new IllegalArgumentException(
                "Marcador inválido: un jugador debe llegar a " + SETS_PARA_GANAR + " sets y el otro menos.");
        }
        this.setsA = setsA;
        this.setsB = setsB;
        this.ganador = (setsA > setsB) ? jugadorA : jugadorB;
    }

    /** Asigna puntos de ranking: 3 al ganador y 1 al perdedor (una sola vez). */
    public void registrarPuntos() {
        if (ganador == null) {
            throw new IllegalStateException("Primero debe registrarse el marcador.");
        }
        if (puntosAplicados) return;
        JugadorTT perdedor = (ganador.equals(jugadorA)) ? jugadorB : jugadorA;
        ganador.sumarPuntos(PUNTOS_VICTORIA);
        perdedor.sumarPuntos(PUNTOS_DERROTA);
        puntosAplicados = true;
    }

    public boolean estaJugado() { return ganador != null; }

    /** false en partidos antiguos que solo guardaron los sets. */
    public boolean tieneDetallePuntos() { return !sets.isEmpty(); }

    public int getIdPartido() { return idPartido; }
    public JugadorTT getJugadorA() { return jugadorA; }
    public JugadorTT getJugadorB() { return jugadorB; }
    public int getSetsA() { return setsA; }
    public int getSetsB() { return setsB; }
    public JugadorTT getGanador() { return ganador; }
    public List<SetTT> getSets() { return Collections.unmodifiableList(sets); }

    /** Total de puntos anotados por A en todos los sets (0 si no hay detalle). */
    public int getPuntosA() {
        int t = 0;
        for (SetTT s : sets) t += s.getPuntosA();
        return t;
    }

    public int getPuntosB() {
        int t = 0;
        for (SetTT s : sets) t += s.getPuntosB();
        return t;
    }

    /** "11-7, 9-11, 11-8" o cadena vacía si no hay detalle. */
    public String detalleSets() {
        return SetTT.aTexto(sets).replace(";", ", ");
    }

    @Override
    public String toString() {
        String res = estaJugado()
            ? setsA + " - " + setsB + (tieneDetallePuntos() ? " (" + detalleSets() + ")" : "")
                + " | Ganador: " + ganador.getNombre()
            : "pendiente";
        return "#" + idPartido + " " + jugadorA.getNombre() + " vs " + jugadorB.getNombre() + " -> " + res;
    }
}
