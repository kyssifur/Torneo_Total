package model.futbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import model.Equipo;
import model.Partido;

/**
 * Partido de futbol. Reemplaza al PartidoVoley mal nombrado del diagrama.
 *
 * Reglas de los eventos:
 *  - Solo se registran cuando el partido ya tiene resultado.
 *  - El jugador debe pertenecer a uno de los dos equipos.
 *  - No se repite un evento identico (mismo tipo, jugador y minuto).
 *  - Los goles registrados de un equipo no superan su marcador (un autogol suma al rival).
 *  - Maximo 2 amarillas y 1 roja por jugador; despues de su expulsion
 *    (roja o segunda amarilla) no puede tener eventos en minutos posteriores.
 */
public class PartidoFutbol extends Partido {

    public static final int MAX_AMARILLAS = 2;
    public static final int MAX_ROJAS = 1;

    private int golesA;
    private int golesB;
    private int penalesA;
    private int penalesB;
    private boolean huboPenales;
    private final ArrayList<EventoPartido> eventos;

    public PartidoFutbol(Equipo equipoA, Equipo equipoB) {
        super(equipoA, equipoB);
        this.eventos = new ArrayList<>();
    }

    @Override
    public void registrarMarcador(int golesA, int golesB) {
        if (isJugado()) {
            throw new IllegalStateException("Ese partido ya tiene resultado");
        }
        if (golesA < 0 || golesB < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
        this.golesA = golesA;
        this.golesB = golesB;
        this.huboPenales = false;
        this.penalesA = 0;
        this.penalesB = 0;
        marcarComoJugado();
    }

    /** Solo se permite tras registrar un empate (para eliminacion directa) y una unica vez. */
    public void registrarPenales(int penalesA, int penalesB) {
        if (!isJugado() || golesA != golesB) {
            throw new IllegalStateException("Los penales solo se registran luego de un empate");
        }
        if (huboPenales) {
            throw new IllegalStateException("Los penales de este partido ya fueron registrados");
        }
        if (penalesA < 0 || penalesB < 0) {
            throw new IllegalArgumentException("Los penales no pueden ser negativos");
        }
        if (penalesA == penalesB) {
            throw new IllegalArgumentException("La tanda de penales no puede terminar empatada");
        }
        this.penalesA = penalesA;
        this.penalesB = penalesB;
        this.huboPenales = true;
    }

    // ------------------------------------------------------------------ eventos

    /** Registra un evento (tras validarlo) y actualiza las estadisticas del jugador. */
    public void agregarEvento(EventoPartido evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento no puede ser nulo");
        }
        if (!isJugado()) {
            throw new IllegalStateException("Registra primero el resultado del partido");
        }
        JugadorFutbol jugador = evento.getJugador();
        if (equipoDe(jugador) == null) {
            throw new IllegalArgumentException("El jugador " + jugador.getNombre()
                    + " no pertenece a ninguno de los equipos de este partido");
        }
        for (EventoPartido e : eventos) {
            if (e.getTipo() == evento.getTipo() && e.getJugador() == jugador
                    && e.getMinuto() == evento.getMinuto()) {
                throw new IllegalArgumentException("Ese evento ya esta registrado (mismo tipo, jugador y minuto)");
            }
        }
        validarDisciplina(evento);
        validarGoles(evento);

        switch (evento.getTipo()) {
            case GOL:
                jugador.registrarGol();
                break;
            case AUTOGOL:
                jugador.registrarAutogol();
                break;
            case TARJETA_AMARILLA:
                jugador.registrarTarjetaAmarilla();
                break;
            case TARJETA_ROJA:
                jugador.registrarTarjetaRoja();
                break;
        }
        eventos.add(evento);
    }

    /** Elimina un evento del partido y devuelve las estadisticas del jugador a su valor anterior. */
    public void quitarEvento(EventoPartido evento) {
        if (evento == null || !eventos.remove(evento)) {
            throw new IllegalArgumentException("El evento no pertenece a este partido");
        }
        JugadorFutbol jugador = evento.getJugador();
        switch (evento.getTipo()) {
            case GOL:
                jugador.quitarGol();
                break;
            case AUTOGOL:
                jugador.quitarAutogol();
                break;
            case TARJETA_AMARILLA:
                jugador.quitarTarjetaAmarilla();
                break;
            case TARJETA_ROJA:
                jugador.quitarTarjetaRoja();
                break;
        }
    }

    /** Equipo al que pertenece el jugador en este partido, o null si no es de ninguno. */
    public Equipo equipoDe(JugadorFutbol jugador) {
        if (getEquipoA().getJugadores().contains(jugador)) {
            return getEquipoA();
        }
        if (getEquipoB().getJugadores().contains(jugador)) {
            return getEquipoB();
        }
        return null;
    }

    private void validarDisciplina(EventoPartido nuevo) {
        JugadorFutbol jugador = nuevo.getJugador();
        ArrayList<EventoPartido> deJugador = new ArrayList<>();
        for (EventoPartido e : eventos) {
            if (e.getJugador() == jugador) {
                deJugador.add(e);
            }
        }
        deJugador.add(nuevo);

        ArrayList<Integer> amarillas = new ArrayList<>();
        int rojas = 0;
        int minutoRoja = 0;
        for (EventoPartido e : deJugador) {
            if (e.getTipo() == EventoPartido.Tipo.TARJETA_AMARILLA) {
                amarillas.add(e.getMinuto());
            } else if (e.getTipo() == EventoPartido.Tipo.TARJETA_ROJA) {
                rojas++;
                minutoRoja = e.getMinuto();
            }
        }
        if (amarillas.size() > MAX_AMARILLAS) {
            throw new IllegalArgumentException(jugador.getNombre()
                    + " ya tiene " + MAX_AMARILLAS + " tarjetas amarillas en este partido");
        }
        if (rojas > MAX_ROJAS) {
            throw new IllegalArgumentException(jugador.getNombre() + " ya tiene tarjeta roja en este partido");
        }

        // Minuto de expulsion: la roja o la segunda amarilla, lo que ocurra primero
        int expulsion = Integer.MAX_VALUE;
        if (amarillas.size() == MAX_AMARILLAS) {
            Collections.sort(amarillas);
            expulsion = amarillas.get(1);
        }
        if (rojas == MAX_ROJAS) {
            expulsion = Math.min(expulsion, minutoRoja);
        }
        if (expulsion != Integer.MAX_VALUE) {
            for (EventoPartido e : deJugador) {
                if (e.getMinuto() > expulsion) {
                    throw new IllegalArgumentException(jugador.getNombre() + " quedaria expulsado en el minuto "
                            + expulsion + " y tendria eventos posteriores");
                }
            }
        }
    }

    private void validarGoles(EventoPartido nuevo) {
        EventoPartido.Tipo tipo = nuevo.getTipo();
        if (tipo != EventoPartido.Tipo.GOL && tipo != EventoPartido.Tipo.AUTOGOL) {
            return;
        }
        Equipo propio = equipoDe(nuevo.getJugador());
        Equipo beneficiario = (tipo == EventoPartido.Tipo.GOL) ? propio : rivalDe(propio);
        int marcador = (beneficiario == getEquipoA()) ? golesA : golesB;
        if (golesRegistrados(beneficiario) + 1 > marcador) {
            throw new IllegalArgumentException("El marcador de " + beneficiario.getNombre() + " es " + marcador
                    + " y ya tiene registrados todos sus goles");
        }
    }

    /** Goles de un equipo segun los eventos: sus goles mas los autogoles del rival. */
    private int golesRegistrados(Equipo beneficiario) {
        int total = 0;
        for (EventoPartido e : eventos) {
            Equipo propio = equipoDe(e.getJugador());
            if (e.getTipo() == EventoPartido.Tipo.GOL && propio == beneficiario) {
                total++;
            } else if (e.getTipo() == EventoPartido.Tipo.AUTOGOL && propio != beneficiario) {
                total++;
            }
        }
        return total;
    }

    private Equipo rivalDe(Equipo equipo) {
        return equipo == getEquipoA() ? getEquipoB() : getEquipoA();
    }

    // ------------------------------------------------------------------ consulta

    @Override
    public Equipo getGanador() {
        if (!isJugado()) {
            return null;
        }
        if (golesA > golesB) return getEquipoA();
        if (golesB > golesA) return getEquipoB();
        if (huboPenales) {
            return penalesA > penalesB ? getEquipoA() : getEquipoB();
        }
        return null; // empate
    }

    public int getGolesA() {
        return golesA;
    }

    public int getGolesB() {
        return golesB;
    }

    public boolean isHuboPenales() {
        return huboPenales;
    }

    public int getPenalesA() {
        return penalesA;
    }

    public int getPenalesB() {
        return penalesB;
    }

    /** Copia de los eventos ordenada por minuto (a igual minuto, por orden de ingreso). */
    public ArrayList<EventoPartido> getEventos() {
        ArrayList<EventoPartido> copia = new ArrayList<>(eventos);
        copia.sort(Comparator.comparingInt(EventoPartido::getMinuto));
        return copia;
    }

    @Override
    public String toString() {
        String texto = getEquipoA().getNombre() + " " + (isJugado() ? golesA : "-") + " vs "
                + (isJugado() ? golesB : "-") + " " + getEquipoB().getNombre();
        if (huboPenales) {
            texto += " (pen. " + penalesA + "-" + penalesB + ")";
        }
        return texto;
    }
}