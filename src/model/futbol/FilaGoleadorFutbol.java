package model.futbol;

/**
 * Una fila de la tabla de goleadores: un jugador y el nombre de su equipo.
 */
public class FilaGoleadorFutbol {

    private final String equipo;
    private final JugadorFutbol jugador;

    public FilaGoleadorFutbol(String equipo, JugadorFutbol jugador) {
        this.equipo = equipo;
        this.jugador = jugador;
    }

    public String getEquipo() {
        return equipo;
    }

    public JugadorFutbol getJugador() {
        return jugador;
    }

    public int getGoles() {
        return jugador.getGoles();
    }
}