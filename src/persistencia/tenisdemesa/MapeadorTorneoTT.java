package persistencia.tenisdemesa;

import model.tenisdemesa.*;
import persistencia.ArchivosCsv;
import persistencia.PersistenciaException;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/** Convierte un torneo en filas CSV y viceversa. No accede al disco. */
public final class MapeadorTorneoTT {
    static final String DEPORTE = "Tenis de Mesa";
    /** Versión que se escribe. La 1 (sin puntos por set) todavía se puede leer. */
    private static final String VERSION = "2";
    private static final String VERSION_SIN_PUNTOS = "1";
    private static final String ETAPA_GRUPOS = "GRUPOS";
    private static final String ETAPA_LLAVES = "LLAVES";

    enum Tabla {
        TORNEO("torneo.csv", "version", "id", "deporte", "nombre", "fecha_inicio", "fecha_fin", "fase"),
        JUGADORES("jugadores.csv", "jugador_id", "nombre", "nivel_fuerza", "ranking"),
        GRUPOS("grupos.csv", "grupo", "jugador_id"),
        PARTIDOS("partidos.csv", "partido_id", "etapa", "jugador_a_id", "jugador_b_id", "jugado", "sets_a", "sets_b", "detalle_sets"),
        LLAVES("llaves.csv", "ronda", "posicion", "bye", "jugador_a_id", "jugador_b_id", "partido_id"),
        CLASIFICADOS("clasificados.csv", "jugador_id", "grupo", "posicion");

        final String archivo;
        final String[] columnas;

        Tabla(String archivo, String... columnas) {
            this.archivo = archivo;
            this.columnas = columnas;
        }
    }

    private MapeadorTorneoTT() {}

    /** Representa el estado completo del torneo; sirve para detectar cambios sin guardar. */
    public static String huella(TorneosIndividual contenedor) {
        StringBuilder huella = new StringBuilder();
        aFilas(contenedor).forEach((tabla, filas) -> {
            huella.append(tabla).append('\n');
            for (String[] fila : filas) huella.append(Arrays.toString(fila)).append('\n');
        });
        return huella.toString();
    }

    // ------------------------------------------------------------------ objeto -> filas
    static Map<Tabla, List<String[]>> aFilas(TorneosIndividual contenedor) {
        TorneoTenisDeMesa t = contenedor.getTorneoTenisDeMesa();
        Map<Tabla, List<String[]>> datos = new EnumMap<>(Tabla.class);
        for (Tabla tabla : Tabla.values()) datos.put(tabla, new ArrayList<>());

        datos.get(Tabla.TORNEO).add(fila(VERSION, contenedor.getIdTorneo(), DEPORTE, t.getNombre(),
            fecha(contenedor.getFechaInicio()), fecha(contenedor.getFechaFin()),
            FaseTorneo.de(t).name()));

        for (JugadorTT j : t.getJugadores()) {
            datos.get(Tabla.JUGADORES).add(fila(j.getId(), j.getNombre(), j.getNivelFuerza(), j.getRanking()));
        }
        for (int g = 0; g < t.getGrupos().size(); g++) {
            for (JugadorTT j : t.getGrupos().get(g)) {
                datos.get(Tabla.GRUPOS).add(fila(g, j.getId()));
            }
        }
        for (PartidoTT p : t.getPartidosGrupo()) {
            datos.get(Tabla.PARTIDOS).add(filaPartido(p, ETAPA_GRUPOS));
        }
        if (t.hayLlaves()) agregarCuadro(t.getCuadro(), datos);
        return datos;
    }

    private static void agregarCuadro(CuadroEliminatorio cuadro, Map<Tabla, List<String[]>> datos) {
        List<List<Cruce>> rondas = cuadro.getRondas();
        for (int r = 0; r < rondas.size(); r++) {
            for (int i = 0; i < rondas.get(r).size(); i++) {
                Cruce c = rondas.get(r).get(i);
                PartidoTT p = c.getPartido();
                datos.get(Tabla.LLAVES).add(fila(r, i, c.esBye(), id(c.getJugadorA()), id(c.getJugadorB()),
                    p == null ? "" : p.getIdPartido()));
                if (p != null) datos.get(Tabla.PARTIDOS).add(filaPartido(p, ETAPA_LLAVES));
            }
        }
        List<Clasificado> clasificados = cuadro.getClasificados();
        clasificados.sort(Comparator.comparingInt(Clasificado::getIndiceGrupo)
            .thenComparingInt(Clasificado::getPosicion));
        for (Clasificado c : clasificados) {
            datos.get(Tabla.CLASIFICADOS).add(fila(c.getJugador().getId(), c.getIndiceGrupo(), c.getPosicion()));
        }
    }

    private static String[] filaPartido(PartidoTT p, String etapa) {
        return fila(p.getIdPartido(), etapa, p.getJugadorA().getId(), p.getJugadorB().getId(),
            p.estaJugado(), p.getSetsA(), p.getSetsB(), SetTT.aTexto(p.getSets()));
    }

    private static String[] fila(Object... valores) {
        return Arrays.stream(valores).map(String::valueOf).toArray(String[]::new);
    }

    private static String id(JugadorTT j) { return j == null ? "" : j.getId(); }

    private static String fecha(Date d) { return d == null ? "" : d.toInstant().toString(); }

    // ------------------------------------------------------------------ filas -> objeto
    static ResumenTorneo aResumen(List<String[]> filasTorneo) {
        String[] f = cabecera(filasTorneo);
        String fase;
        try {
            fase = FaseTorneo.valueOf(f[6]).getEtiqueta();
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Fase desconocida en torneo.csv: " + f[6], e);
        }
        return new ResumenTorneo(numero(f[1], Tabla.TORNEO, 1), f[2], f[3], leerFecha(f[4]), fase);
    }

    static TorneosIndividual aTorneo(Map<Tabla, List<String[]>> datos) {
        List<String[]> partidos = datos.get(Tabla.PARTIDOS);
        for (int i = 0; i < partidos.size(); i++) {
            // Archivos de la versión 1: sin la columna detalle_sets.
            if (partidos.get(i).length == Tabla.PARTIDOS.columnas.length - 1) {
                partidos.set(i, Arrays.copyOf(partidos.get(i), Tabla.PARTIDOS.columnas.length));
                partidos.get(i)[Tabla.PARTIDOS.columnas.length - 1] = "";
            }
        }
        datos.forEach((tabla, filas) -> filas.forEach(
            f -> ArchivosCsv.exigirColumnas(f, tabla.columnas.length, tabla.archivo)));
        try {
            return reconstruir(datos);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new PersistenciaException("Los datos guardados no son válidos: " + e.getMessage(), e);
        }
    }

    private static TorneosIndividual reconstruir(Map<Tabla, List<String[]>> datos) {
        String[] cab = cabecera(datos.get(Tabla.TORNEO));

        Map<String, JugadorTT> jugadores = new LinkedHashMap<>();
        for (String[] f : datos.get(Tabla.JUGADORES)) {
            JugadorTT j = new JugadorTT(f[1], f[0], numero(f[2], Tabla.JUGADORES, 2));
            j.setRanking(numero(f[3], Tabla.JUGADORES, 3));
            if (jugadores.put(f[0], j) != null) {
                throw new PersistenciaException("ID de jugador repetido en jugadores.csv: " + f[0]);
            }
        }

        List<List<JugadorTT>> grupos = new ArrayList<>();
        for (String[] f : datos.get(Tabla.GRUPOS)) {
            int g = numero(f[0], Tabla.GRUPOS, 0);
            if (g == grupos.size()) grupos.add(new ArrayList<>());
            if (g != grupos.size() - 1) {
                throw new PersistenciaException("Grupos desordenados en grupos.csv.");
            }
            grupos.get(g).add(buscarJugador(jugadores, f[1]));
        }

        List<JugadorTT> agrupados = grupos.stream().flatMap(List::stream).collect(Collectors.toList());
        if (!grupos.isEmpty() && (agrupados.size() != jugadores.size()
                || new HashSet<>(agrupados).size() != jugadores.size())) {
            throw new PersistenciaException("grupos.csv no asigna cada jugador a un único grupo.");
        }

        List<PartidoTT> partidosGrupo = new ArrayList<>();
        Map<Integer, PartidoTT> partidosLlaves = new HashMap<>();
        Set<Integer> idsUsados = new HashSet<>();
        for (String[] f : datos.get(Tabla.PARTIDOS)) {
            int idPartido = numero(f[0], Tabla.PARTIDOS, 0);
            if (!idsUsados.add(idPartido)) {
                throw new PersistenciaException("ID de partido repetido en partidos.csv: " + idPartido);
            }
            PartidoTT p = PartidoTT.restaurar(idPartido,
                buscarJugador(jugadores, f[2]), buscarJugador(jugadores, f[3]), booleano(f[4]),
                numero(f[5], Tabla.PARTIDOS, 5), numero(f[6], Tabla.PARTIDOS, 6), SetTT.desdeTexto(f[7]));
            if (ETAPA_GRUPOS.equals(f[1])) partidosGrupo.add(p);
            else if (ETAPA_LLAVES.equals(f[1])) partidosLlaves.put(idPartido, p);
            else throw new PersistenciaException("Etapa desconocida en partidos.csv: " + f[1]);
        }

        int esperados = grupos.stream().mapToInt(g -> g.size() * (g.size() - 1) / 2).sum();
        if (partidosGrupo.size() != esperados) {
            throw new PersistenciaException("Faltan o sobran partidos de grupo en partidos.csv.");
        }

        TorneoTenisDeMesa torneo = TorneoTenisDeMesa.restaurar(cab[3], new ArrayList<>(jugadores.values()),
            grupos, partidosGrupo, reconstruirCuadro(datos, jugadores, partidosLlaves));

        if (!FaseTorneo.de(torneo).name().equals(cab[6])) {
            throw new PersistenciaException("La fase guardada no coincide con los partidos: el torneo está incompleto.");
        }
        return TorneosIndividual.restaurar(numero(cab[1], Tabla.TORNEO, 1),
            leerFecha(cab[4]), cab[5].isEmpty() ? null : leerFecha(cab[5]), torneo);
    }

    private static CuadroEliminatorio reconstruirCuadro(Map<Tabla, List<String[]>> datos,
                                                        Map<String, JugadorTT> jugadores,
                                                        Map<Integer, PartidoTT> partidos) {
        if (datos.get(Tabla.LLAVES).isEmpty()) return null;

        List<List<Cruce>> rondas = new ArrayList<>();
        int enlazados = 0;
        for (String[] f : datos.get(Tabla.LLAVES)) {
            int r = numero(f[0], Tabla.LLAVES, 0);
            if (r == rondas.size()) rondas.add(new ArrayList<>());
            if (r != rondas.size() - 1 || numero(f[1], Tabla.LLAVES, 1) != rondas.get(r).size()) {
                throw new PersistenciaException("Cruces desordenados en llaves.csv.");
            }
            JugadorTT a = f[3].isEmpty() ? null : buscarJugador(jugadores, f[3]);
            JugadorTT b = f[4].isEmpty() ? null : buscarJugador(jugadores, f[4]);
            if (booleano(f[2])) {
                rondas.get(r).add(Cruce.restaurarBye(a));
                continue;
            }
            PartidoTT p = null;
            if (!f[5].isEmpty()) {
                p = partidos.get(numero(f[5], Tabla.LLAVES, 5));
                if (p == null || !p.getJugadorA().equals(a) || !p.getJugadorB().equals(b)) {
                    throw new PersistenciaException("llaves.csv no coincide con el partido " + f[5] + ".");
                }
                enlazados++;
            }
            // El partido ya trae sus jugadores: se reutilizan las mismas instancias.
            rondas.get(r).add(Cruce.restaurar(a, b, p));
        }
        if (enlazados != partidos.size()) {
            throw new PersistenciaException("Hay partidos de llaves que no aparecen en llaves.csv.");
        }

        List<Clasificado> clasificados = new ArrayList<>();
        for (String[] f : datos.get(Tabla.CLASIFICADOS)) {
            clasificados.add(new Clasificado(buscarJugador(jugadores, f[0]),
                numero(f[1], Tabla.CLASIFICADOS, 1), numero(f[2], Tabla.CLASIFICADOS, 2)));
        }
        return CuadroEliminatorio.restaurar(rondas, clasificados);
    }

    private static String[] cabecera(List<String[]> filas) {
        if (filas.size() != 1) {
            throw new PersistenciaException("torneo.csv debe tener exactamente una fila de datos.");
        }
        String[] f = filas.get(0);
        ArchivosCsv.exigirColumnas(f, Tabla.TORNEO.columnas.length, Tabla.TORNEO.archivo);
        if (!VERSION.equals(f[0]) && !VERSION_SIN_PUNTOS.equals(f[0])) {
            throw new PersistenciaException("Versión de archivo no soportada: " + f[0]);
        }
        return f;
    }

    private static JugadorTT buscarJugador(Map<String, JugadorTT> jugadores, String id) {
        JugadorTT j = jugadores.get(id);
        if (j == null) throw new PersistenciaException("Se referencia un jugador inexistente: \"" + id + "\"");
        return j;
    }

    private static int numero(String valor, Tabla tabla, int columna) {
        return ArchivosCsv.entero(valor, tabla.archivo, tabla.columnas[columna]);
    }

    private static boolean booleano(String valor) {
        if (!"true".equals(valor) && !"false".equals(valor)) {
            throw new PersistenciaException("Se esperaba true o false y se encontró \"" + valor + "\".");
        }
        return Boolean.parseBoolean(valor);
    }

    private static Date leerFecha(String valor) {
        try {
            return Date.from(Instant.parse(valor));
        } catch (DateTimeParseException e) {
            throw new PersistenciaException("Fecha inválida en torneo.csv: \"" + valor + "\"", e);
        }
    }
}
