package model.tenisdemesa;

public class Cruce {
    private final boolean bye;
    private JugadorTT jugadorA;
    private JugadorTT jugadorB;
    private PartidoTT partido;

    private Cruce(boolean bye, JugadorTT jugadorA, JugadorTT jugadorB) {
        this.bye = bye;
        this.jugadorA = jugadorA;
        this.jugadorB = jugadorB;
        crearPartidoSiCorresponde();
    }

    static Cruce conBye(JugadorTT jugador) { return new Cruce(true, jugador, null); }
    static Cruce enfrentamiento(JugadorTT a, JugadorTT b) { return new Cruce(false, a, b); }
    static Cruce porDefinir() { return new Cruce(false, null, null); }

    public static Cruce restaurarBye(JugadorTT jugador) {
        if (jugador == null) throw new IllegalArgumentException("Un BYE necesita un jugador.");
        return conBye(jugador);
    }

    public static Cruce restaurar(JugadorTT a, JugadorTT b, PartidoTT partido) {
        if ((partido == null) == (a != null && b != null)) {
            throw new IllegalArgumentException("Un cruce tiene partido solo cuando están sus dos jugadores.");
        }
        Cruce cruce = porDefinir();
        cruce.jugadorA = a;
        cruce.jugadorB = b;
        cruce.partido = partido;
        return cruce;
    }

    void asignar(JugadorTT a, JugadorTT b) {
        if (bye || partido != null) return;
        this.jugadorA = a;
        this.jugadorB = b;
        crearPartidoSiCorresponde();
    }

    private void crearPartidoSiCorresponde() {
        if (!bye && jugadorA != null && jugadorB != null) {
            partido = new PartidoTT(jugadorA, jugadorB);
        }
    }

    public boolean esBye() { return bye; }
    public JugadorTT getJugadorA() { return jugadorA; }
    public JugadorTT getJugadorB() { return jugadorB; }
    public PartidoTT getPartido() { return partido; }
    public boolean estaPendiente() { return partido != null && !partido.estaJugado(); }

    public JugadorTT getGanador() {
        if (bye) return jugadorA;
        return partido == null ? null : partido.getGanador();
    }

    @Override
    public String toString() {
        if (bye) return "BYE: " + jugadorA.getNombre() + " pasa directo";
        if (partido != null) return partido.toString();
        return nombre(jugadorA) + " vs " + nombre(jugadorB);
    }

    private static String nombre(JugadorTT j) {
        return j == null ? "por definir" : j.getNombre();
    }
}
