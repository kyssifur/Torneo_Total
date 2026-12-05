package persistencia.futbol;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Equipo;
import model.futbol.EquipoFutbol;
import model.futbol.EventoPartido;
import model.futbol.JugadorFutbol;
import model.futbol.PartidoFutbol;
import model.futbol.TorneoFutbol;
import persistencia.ArchivosCsv;
import persistencia.PersistenciaException;
import persistencia.Repositorio;

/**
 * Guarda y carga un TorneoFutbol en archivos CSV dentro de datos/futbol/:
 *
 *   torneo.csv     nombre del torneo y si ya se genero el fixture
 *   equipos.csv    un equipo por linea (el ORDEN importa: define el fixture)
 *   jugadores.csv  un jugador por linea, con el equipo al que pertenece
 *   partidos.csv   resultado de cada partido del fixture (por posicion)
 *   eventos.csv    goles y tarjetas de cada partido
 *
 * No se guardan los goles ni las tarjetas de cada jugador: se recalculan al
 * volver a registrar los eventos (PartidoFutbol.agregarEvento actualiza al jugador).
 * Tampoco se guarda la tabla de posiciones: TorneoFutbol la calcula.
 * El fixture no se guarda: crearLlaves() lo regenera igual a partir del orden de equipos.
 *
 * Cumple el contrato compartido persistencia.Repositorio (guardar() y cargar() sin parametros):
 * por eso el repositorio recuerda el torneo con el que trabaja (getTorneo / setTorneo).
 */
public class RepositorioFutbolArchivo implements Repositorio {

    private static final String DEPORTE = "futbol";

    private static final String A_TORNEO = "torneo.csv";
    private static final String A_EQUIPOS = "equipos.csv";
    private static final String A_JUGADORES = "jugadores.csv";
    private static final String A_PARTIDOS = "partidos.csv";
    private static final String A_EVENTOS = "eventos.csv";

    private static final String[] ENC_TORNEO = {"nombre", "fixtureGenerado"};
    private static final String[] ENC_EQUIPOS = {"nombre", "ranking", "fuerza"};
    private static final String[] ENC_JUGADORES = {"equipo", "id", "nombre", "posicion", "camiseta", "titular"};
    private static final String[] ENC_PARTIDOS = {"indice", "equipoA", "equipoB", "jugado",
        "golesA", "golesB", "huboPenales", "penalesA", "penalesB"};
    private static final String[] ENC_EVENTOS = {"partido", "tipo", "equipo", "jugadorId", "minuto"};

    private final Path carpeta;
    private TorneoFutbol torneo;

    /** Trabaja con el torneo dado y usa la carpeta estandar datos/futbol/. */
    public RepositorioFutbolArchivo(TorneoFutbol torneo) {
        this(torneo, ArchivosCsv.carpetaDeporte(DEPORTE));
    }

    /** Igual, pero con otra carpeta (util para pruebas). */
    public RepositorioFutbolArchivo(TorneoFutbol torneo, Path carpeta) {
        setTorneo(torneo);
        this.carpeta = carpeta;
    }

    /** Torneo actual: tras cargar() es el que se leyo del disco. */
    public TorneoFutbol getTorneo() {
        return torneo;
    }

    /** Cambia el torneo que se guarda (por ejemplo cuando se crea uno nuevo). */
    public void setTorneo(TorneoFutbol torneo) {
        if (torneo == null) {
            throw new IllegalArgumentException("El torneo no puede ser nulo");
        }
        this.torneo = torneo;
    }

    private Path ruta(String archivo) {
        return carpeta.resolve(archivo);
    }

    // ================================================================== guardar

    @Override
    public void guardar() {
        List<String[]> filasEquipos = new ArrayList<>();
        List<String[]> filasJugadores = new ArrayList<>();
        Map<JugadorFutbol, String> equipoDe = new IdentityHashMap<>();

        for (Equipo e : torneo.getEquipos()) {
            if (!(e instanceof EquipoFutbol)) {
                throw new PersistenciaException("El torneo tiene un equipo que no es de fútbol: " + e.getNombre());
            }
            EquipoFutbol equipo = (EquipoFutbol) e;
            filasEquipos.add(new String[] {equipo.getNombre(),
                String.valueOf(equipo.getRanking()), String.valueOf(equipo.getFuerza())});
            for (JugadorFutbol j : equipo.getPlantel()) {
                equipoDe.put(j, equipo.getNombre());
                filasJugadores.add(new String[] {equipo.getNombre(), j.getId(), j.getNombre(),
                    j.getPosicion(), String.valueOf(j.getNumeroCamiseta()), String.valueOf(j.isTitular())});
            }
        }

        List<String[]> filasPartidos = new ArrayList<>();
        List<String[]> filasEventos = new ArrayList<>();
        List<PartidoFutbol> partidos = torneo.getPartidos();
        for (int i = 0; i < partidos.size(); i++) {
            PartidoFutbol p = partidos.get(i);
            filasPartidos.add(new String[] {String.valueOf(i),
                p.getEquipoA().getNombre(), p.getEquipoB().getNombre(),
                String.valueOf(p.isJugado()),
                String.valueOf(p.getGolesA()), String.valueOf(p.getGolesB()),
                String.valueOf(p.isHuboPenales()),
                String.valueOf(p.getPenalesA()), String.valueOf(p.getPenalesB())});
            for (EventoPartido ev : p.getEventos()) {
                String equipoJugador = equipoDe.get(ev.getJugador());
                if (equipoJugador == null) {
                    throw new PersistenciaException("Un evento del partido " + (i + 1)
                            + " usa un jugador que no pertenece a ningún equipo del torneo.");
                }
                filasEventos.add(new String[] {String.valueOf(i), ev.getTipo().name(),
                    equipoJugador, ev.getJugador().getId(), String.valueOf(ev.getMinuto())});
            }
        }

        crearCarpeta();
        List<String[]> filaTorneo = new ArrayList<>();
        filaTorneo.add(new String[] {torneo.getNombre(), String.valueOf(!partidos.isEmpty())});
        ArchivosCsv.escribir(ruta(A_TORNEO), ENC_TORNEO, filaTorneo);
        ArchivosCsv.escribir(ruta(A_EQUIPOS), ENC_EQUIPOS, filasEquipos);
        ArchivosCsv.escribir(ruta(A_JUGADORES), ENC_JUGADORES, filasJugadores);
        ArchivosCsv.escribir(ruta(A_PARTIDOS), ENC_PARTIDOS, filasPartidos);
        ArchivosCsv.escribir(ruta(A_EVENTOS), ENC_EVENTOS, filasEventos);
    }

    // ================================================================== cargar

    @Override
    public void cargar() {
        List<String[]> filasTorneo = ArchivosCsv.leer(ruta(A_TORNEO));
        if (filasTorneo.isEmpty()) {
            return; // todavia no hay nada guardado: se queda con el torneo actual
        }
        try {
            // Se arma un torneo nuevo y solo al final reemplaza al actual:
            // si algo falla, el torneo actual no se pierde.
            this.torneo = reconstruir(filasTorneo.get(0));
        } catch (IllegalArgumentException | IllegalStateException e) {
            // el modelo rechazo un dato (id repetido, minuto invalido, etc.)
            throw new PersistenciaException("Los datos guardados de fútbol no son válidos: "
                    + e.getMessage(), e);
        }
    }

    private TorneoFutbol reconstruir(String[] filaTorneo) {
        ArchivosCsv.exigirColumnas(filaTorneo, 2, A_TORNEO);
        TorneoFutbol torneo = new TorneoFutbol(filaTorneo[0]);
        boolean fixtureGenerado = booleano(filaTorneo[1], A_TORNEO, "fixtureGenerado");

        // ---- equipos (en el mismo orden en que se guardaron)
        Map<String, EquipoFutbol> porNombre = new LinkedHashMap<>();
        for (String[] f : ArchivosCsv.leer(ruta(A_EQUIPOS))) {
            ArchivosCsv.exigirColumnas(f, 3, A_EQUIPOS);
            EquipoFutbol equipo = new EquipoFutbol(f[0],
                    ArchivosCsv.entero(f[1], A_EQUIPOS, "ranking"),
                    ArchivosCsv.entero(f[2], A_EQUIPOS, "fuerza"));
            porNombre.put(equipo.getNombre(), equipo);
        }

        // ---- jugadores dentro de su equipo
        for (String[] f : ArchivosCsv.leer(ruta(A_JUGADORES))) {
            ArchivosCsv.exigirColumnas(f, 6, A_JUGADORES);
            EquipoFutbol equipo = buscarEquipo(porNombre, f[0], A_JUGADORES);
            equipo.addJugador(new JugadorFutbol(f[2], f[1], f[3],
                    ArchivosCsv.entero(f[4], A_JUGADORES, "camiseta"),
                    booleano(f[5], A_JUGADORES, "titular")));
        }

        for (EquipoFutbol e : porNombre.values()) {
            torneo.registrarEquipoExistente(e);
        }

        // ---- fixture y resultados
        if (fixtureGenerado) {
            torneo.crearLlaves();
            List<PartidoFutbol> partidos = torneo.getPartidos();
            restaurarPartidos(torneo, partidos);
            restaurarEventos(partidos, porNombre);
        }
        return torneo;
    }

    private void restaurarPartidos(TorneoFutbol torneo, List<PartidoFutbol> partidos) {
        List<String[]> filas = ArchivosCsv.leer(ruta(A_PARTIDOS));
        if (filas.size() != partidos.size()) {
            throw new PersistenciaException("El archivo " + A_PARTIDOS + " tiene " + filas.size()
                    + " partidos y el fixture generado tiene " + partidos.size() + ".");
        }
        for (String[] f : filas) {
            ArchivosCsv.exigirColumnas(f, 9, A_PARTIDOS);
            int indice = indiceValido(f[0], partidos.size(), A_PARTIDOS);
            PartidoFutbol p = partidos.get(indice);
            if (!p.getEquipoA().getNombre().equals(f[1]) || !p.getEquipoB().getNombre().equals(f[2])) {
                throw new PersistenciaException("El partido " + (indice + 1) + " de " + A_PARTIDOS
                        + " (" + f[1] + " vs " + f[2] + ") no coincide con el fixture generado ("
                        + p.getEquipoA().getNombre() + " vs " + p.getEquipoB().getNombre() + ").");
            }
            if (booleano(f[3], A_PARTIDOS, "jugado")) {
                torneo.registrarResultado(indice,
                        ArchivosCsv.entero(f[4], A_PARTIDOS, "golesA"),
                        ArchivosCsv.entero(f[5], A_PARTIDOS, "golesB"));
                if (booleano(f[6], A_PARTIDOS, "huboPenales")) {
                    p.registrarPenales(
                            ArchivosCsv.entero(f[7], A_PARTIDOS, "penalesA"),
                            ArchivosCsv.entero(f[8], A_PARTIDOS, "penalesB"));
                }
            }
        }
    }

    private void restaurarEventos(List<PartidoFutbol> partidos, Map<String, EquipoFutbol> porNombre) {
        for (String[] f : ArchivosCsv.leer(ruta(A_EVENTOS))) {
            ArchivosCsv.exigirColumnas(f, 5, A_EVENTOS);
            int indice = indiceValido(f[0], partidos.size(), A_EVENTOS);
            EventoPartido.Tipo tipo;
            try {
                tipo = EventoPartido.Tipo.valueOf(f[1].trim());
            } catch (IllegalArgumentException e) {
                throw new PersistenciaException("Dato invalido en " + A_EVENTOS
                        + ", columna 'tipo': \"" + f[1] + "\" no es un tipo de evento.", e);
            }
            JugadorFutbol jugador = buscarJugador(buscarEquipo(porNombre, f[2], A_EVENTOS), f[3]);
            partidos.get(indice).agregarEvento(new EventoPartido(tipo, jugador,
                    ArchivosCsv.entero(f[4], A_EVENTOS, "minuto")));
        }
    }
    /** Copia los CSV actuales a una carpeta con fecha, para no perderlos si estaban danados. */
    public Path respaldarArchivos() {
        Path destino = carpeta.resolve("respaldo-"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")));
        try {
            Files.createDirectories(destino);
            for (String nombre : new String[] {A_TORNEO, A_EQUIPOS, A_JUGADORES, A_PARTIDOS, A_EVENTOS}) {
                Path origen = ruta(nombre);
                if (Files.exists(origen)) {
                    Files.copy(origen, destino.resolve(nombre));
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo respaldar los archivos en " + destino, e);
        }
        return destino;
    }

    // ------------------------------------------------------------------ ayudas

    /** ArchivosCsv.carpetaDeporte ya crea la carpeta estandar; esto cubre una carpeta personalizada. */
    private void crearCarpeta() {
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo crear la carpeta " + carpeta, e);
        }
    }

    /** Convierte "true"/"false" a boolean, con un mensaje claro si el archivo esta danado. */
    private static boolean booleano(String valor, String archivo, String columna) {
        String texto = valor.trim();
        if (texto.equalsIgnoreCase("true")) {
            return true;
        }
        if (texto.equalsIgnoreCase("false")) {
            return false;
        }
        throw new PersistenciaException("Dato invalido en " + archivo + ", columna '"
                + columna + "': \"" + valor + "\" debe ser true o false.");
    }

    private static EquipoFutbol buscarEquipo(Map<String, EquipoFutbol> porNombre, String nombre, String archivo) {
        EquipoFutbol e = porNombre.get(nombre);
        if (e == null) {
            throw new PersistenciaException("En " + archivo + " aparece el equipo \"" + nombre
                    + "\", que no existe en equipos.csv.");
        }
        return e;
    }

    private static JugadorFutbol buscarJugador(EquipoFutbol equipo, String id) {
        for (JugadorFutbol j : equipo.getPlantel()) {
            if (j.getId().equals(id)) {
                return j;
            }
        }
        throw new PersistenciaException("En " + A_EVENTOS + " aparece el jugador con id \"" + id
                + "\" que no pertenece al equipo " + equipo.getNombre() + ".");
    }

    private static int indiceValido(String texto, int cantidad, String archivo) {
        int indice = ArchivosCsv.entero(texto, archivo, "indice/partido");
        if (indice < 0 || indice >= cantidad) {
            throw new PersistenciaException("En " + archivo + " aparece el partido " + indice
                    + ", pero el fixture solo tiene " + cantidad + " partidos.");
        }
        return indice;
    }
}