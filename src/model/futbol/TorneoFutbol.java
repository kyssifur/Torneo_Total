package model.futbol;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import model.Equipo;
import model.Jugador;

/**
 * Torneo de futbol en formato liga (todos contra todos, una vuelta).
 * Puntos: 3 por victoria y 1 por empate.
 * No imprime nada por consola: devuelve datos para que la vista (GUI) los muestre.
 */
public class TorneoFutbol {

    /** Titulares que necesita cada equipo para poder generar el fixture. */
    public static final int MIN_TITULARES = 11;

    private final String nombre;
    private final ArrayList<Equipo> equipos;
    private final ArrayList<PartidoFutbol> partidos;
    private boolean fixtureGenerado;

    public TorneoFutbol(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del torneo es obligatorio");
        }
        this.nombre = nombre;
        this.equipos = new ArrayList<>();
        this.partidos = new ArrayList<>();
        this.fixtureGenerado = false;
    }

    public void registrarEquipoExistente(Equipo nuevo) {
        if (fixtureGenerado) {
            throw new IllegalStateException("No se pueden agregar equipos despues de generar el fixture");
        }
        if (nuevo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo");
        }
        for (Equipo inscrito : equipos) {
            if (inscrito == nuevo) {
                throw new IllegalArgumentException("El equipo " + nuevo.getNombre() + " ya esta inscrito");
            }
            if (inscrito.getNombre().equalsIgnoreCase(nuevo.getNombre())) {
                throw new IllegalArgumentException("Ya existe un equipo llamado " + nuevo.getNombre());
            }
        }
        for (Jugador nuevoJugador : nuevo.getJugadores()) {
            Equipo duenio = equipoConJugadorId(nuevoJugador.getId());
            if (duenio != null) {
                throw new IllegalArgumentException("El ID " + nuevoJugador.getId()
                        + " ya lo usa un jugador de " + duenio.getNombre());
            }
        }
        equipos.add(nuevo);
    }

    /** Agrega un jugador a un equipo inscrito, verificando que su ID no exista en ningun equipo del torneo.
     *  Se permite aun con el fixture generado (suplentes durante el torneo). */
    public void agregarJugador(EquipoFutbol equipo, JugadorFutbol jugador) {
        if (equipo == null || jugador == null) {
            throw new IllegalArgumentException("Equipo y jugador son obligatorios");
        }
        boolean inscrito = false;
        for (Equipo e : equipos) {
            if (e == equipo) {
                inscrito = true;
                break;
            }
        }
        if (!inscrito) {
            throw new IllegalArgumentException("El equipo " + equipo.getNombre() + " no esta inscrito en el torneo");
        }
        Equipo duenio = equipoConJugadorId(jugador.getId());
        if (duenio != null) {
            throw new IllegalArgumentException("El ID " + jugador.getId()
                    + " ya lo usa un jugador de " + duenio.getNombre());
        }
        equipo.addJugador(jugador);
    }

    /** Equipo que ya tiene un jugador con ese ID, o null si el ID esta libre. */
    private Equipo equipoConJugadorId(String id) {
        for (Equipo e : equipos) {
            for (Jugador j : e.getJugadores()) {
                if (j.getId().equals(id)) {
                    return e;
                }
            }
        }
        return null;
    }

    /** Genera todos los partidos: cada equipo juega una vez contra los demas. */
    public void crearLlaves() {
        if (equipos.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 equipos");
        }
        if (fixtureGenerado) {
            throw new IllegalStateException("El fixture ya fue generado");
        }
        for (Equipo e : equipos) {
            int titulares = (e instanceof EquipoFutbol) ? ((EquipoFutbol) e).contarTitulares() : 0;
            if (titulares < MIN_TITULARES) {
                throw new IllegalStateException("El equipo " + e.getNombre() + " tiene " + titulares
                        + " titulares y se necesitan " + MIN_TITULARES + " para generar el fixture");
            }
        }
        for (int i = 0; i < equipos.size(); i++) {
            for (int j = i + 1; j < equipos.size(); j++) {
                partidos.add(new PartidoFutbol(equipos.get(i), equipos.get(j)));
            }
        }
        fixtureGenerado = true;
    }

    /** Registra el resultado del partido en la posicion indicada del fixture. */
    public void registrarResultado(int indicePartido, int golesA, int golesB) {
        if (indicePartido < 0 || indicePartido >= partidos.size()) {
            throw new IllegalArgumentException("Selecciona un partido");
        }
        if (golesA < 0 || golesB < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
        PartidoFutbol partido = partidos.get(indicePartido);
        if (partido.isJugado()) {
            throw new IllegalStateException("Ese partido ya tiene resultado");
        }
        partido.registrarMarcador(golesA, golesB);
    }

    /** Calcula la tabla ordenada: puntos, diferencia de goles, goles a favor. */
    public ArrayList<FilaPosicionFutbol> calcularTabla() {
        HashMap<Equipo, FilaPosicionFutbol> filas = new HashMap<>();
        for (Equipo e : equipos) {
            filas.put(e, new FilaPosicionFutbol(e));
        }
        for (PartidoFutbol p : partidos) {
            if (p.isJugado()) {
                filas.get(p.getEquipoA()).registrarPartido(p.getGolesA(), p.getGolesB());
                filas.get(p.getEquipoB()).registrarPartido(p.getGolesB(), p.getGolesA());
            }
        }
        ArrayList<FilaPosicionFutbol> tabla = new ArrayList<>(filas.values());
        tabla.sort(Comparator
                .comparingInt(FilaPosicionFutbol::getPuntos).reversed()
                .thenComparing(Comparator.comparingInt(FilaPosicionFutbol::getDiferenciaGoles).reversed())
                .thenComparing(Comparator.comparingInt(FilaPosicionFutbol::getGolesFavor).reversed())
                .thenComparing(f -> f.getEquipo().getNombre()));
        return tabla;
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Equipo> getEquipos() {
        return new ArrayList<>(equipos);
    }

    public ArrayList<PartidoFutbol> getPartidos() {
        return new ArrayList<>(partidos);
    }
}