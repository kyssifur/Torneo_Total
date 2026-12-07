package controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import model.Equipo;
import model.futbol.EquipoFutbol;
import model.futbol.EventoPartido;
import model.futbol.FilaGoleadorFutbol;
import model.futbol.FilaPosicionFutbol;
import model.futbol.JugadorFutbol;
import model.futbol.PartidoFutbol;
import model.futbol.TorneoFutbol;
import persistencia.ArchivosCsv;
import persistencia.PersistenciaException;
import persistencia.futbol.RepositorioFutbolArchivo;

/**
 * Controlador del modulo de futbol.
 * Todo cambio pasa por aqui.
 * Las excepciones del modelo (IllegalArgumentException / IllegalStateException)
 * se dejan subir para que la vista las muestre al usuario.
 * Los datos se guardan en datos/futbol/ (CSV) tras cada cambio y se cargan al crear el controlador.
 * Ademas se pueden guardar copias con nombre en datos/futbol/torneos/<nombre>/ y volver a abrirlas.
 */
public class FutbolController {

    private TorneoFutbol torneo;
    private final RepositorioFutbolArchivo repositorio;
    private String errorCarga; // null si los datos se cargaron bien (o no habia nada guardado)

    public FutbolController() {
        // El repositorio empieza con un torneo vacio; si hay datos guardados, cargar() lo reemplaza.
        repositorio = new RepositorioFutbolArchivo(new TorneoFutbol("Torneo de Fútbol"));
        try {
            repositorio.cargar();
        } catch (PersistenciaException ex) {
            // Antes de que el primer cambio sobrescriba los archivos danados, se guarda una copia.
            String msg = ex.getMessage();
            try {
                Path respaldo = repositorio.respaldarArchivos();
                msg += "\nSe guardó una copia de los archivos originales en:\n" + respaldo;
            } catch (PersistenciaException ex2) {
                msg += "\n(No se pudo respaldar los archivos originales: " + ex2.getMessage() + ")";
            }
            errorCarga = msg;
        }
        this.torneo = repositorio.getTorneo();
    }

    /** Mensaje si los archivos guardados estaban danados y se arranco vacio; si no, null. */
    public String getErrorCarga() {
        return errorCarga;
    }

    /** Guarda el torneo actual en disco. Se llama tras cada cambio. */
    private void guardar() {
        try {
            repositorio.guardar();
        } catch (PersistenciaException ex) {
            // Se convierte en IllegalStateException para que la vista la muestre como aviso.
            throw new IllegalStateException("El cambio se hizo, pero no se pudo guardar en disco: "
                    + ex.getMessage(), ex);
        }
    }

    // ---------- Torneo ----------

    /** Reemplaza el torneo actual por uno nuevo y vacio. */
    public void nuevoTorneo(String nombre) {
        this.torneo = new TorneoFutbol(nombre.trim()); // si el nombre es invalido lanza antes de reemplazar
        repositorio.setTorneo(this.torneo);
        guardar();
    }

    public String getNombreTorneo() {
        return torneo.getNombre();
    }

    // ---------- Guardar como / Abrir ----------

    private Path carpetaGuardados() {
        return ArchivosCsv.carpetaDeporte("futbol").resolve("torneos");
    }

    /** Quita caracteres que no sirven como nombre de carpeta. */
    private String nombreSeguro(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        if (limpio.isEmpty() || limpio.startsWith(".")) {
            throw new IllegalArgumentException("Escribe un nombre válido para guardar el torneo");
        }
        return limpio;
    }

    public boolean existeGuardado(String nombre) {
        return Files.isDirectory(carpetaGuardados().resolve(nombreSeguro(nombre)));
    }

    /** Copia el torneo actual a datos/futbol/torneos/<nombre>/ (sobrescribe si ya existe). */
    public void guardarComo(String nombre) {
        Path destino = carpetaGuardados().resolve(nombreSeguro(nombre));
        try {
            new RepositorioFutbolArchivo(torneo, destino).guardar();
        } catch (PersistenciaException ex) {
            throw new IllegalStateException("No se pudo guardar el torneo: " + ex.getMessage(), ex);
        }
    }

    /** Nombres de los torneos guardados, en orden alfabético. */
    public List<String> listarGuardados() {
        Path base = carpetaGuardados();
        if (!Files.isDirectory(base)) {
            return new ArrayList<>();
        }
        try (Stream<Path> hijos = Files.list(base)) {
            return hijos.filter(p -> Files.isRegularFile(p.resolve("torneo.csv")))
                    .map(p -> p.getFileName().toString())
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la carpeta de torneos guardados", e);
        }
    }

    /** Carga un torneo guardado y lo deja como torneo actual. Si falla, el actual no cambia. */
    public void abrirGuardado(String nombre) {
        Path origen = carpetaGuardados().resolve(nombreSeguro(nombre));
        Path archivoTorneo = origen.resolve("torneo.csv");
        if (!Files.isRegularFile(archivoTorneo)) {
            throw new IllegalArgumentException("No existe el torneo guardado \"" + nombre + "\"");
        }
        TorneoFutbol cargado;
        try {
            if (ArchivosCsv.leer(archivoTorneo).isEmpty()) {
                throw new IllegalStateException("El torneo guardado \"" + nombre + "\" está vacío o dañado");
            }
            RepositorioFutbolArchivo lector = new RepositorioFutbolArchivo(new TorneoFutbol("temporal"), origen);
            lector.cargar();
            cargado = lector.getTorneo();
        } catch (PersistenciaException ex) {
            throw new IllegalStateException("No se pudo abrir el torneo: " + ex.getMessage(), ex);
        }
        this.torneo = cargado;
        repositorio.setTorneo(cargado);
        guardar(); // pasa a ser el torneo actual y se autoguarda en datos/futbol/
    }

    // ---------- Equipos y jugadores ----------

    public void registrarEquipo(String nombre, int ranking, int nivelFuerza) {
        torneo.registrarEquipoExistente(new EquipoFutbol(nombre.trim(), ranking, nivelFuerza));
        guardar();
    }

    public ArrayList<EquipoFutbol> getEquipos() {
        ArrayList<EquipoFutbol> lista = new ArrayList<>();
        for (Equipo e : torneo.getEquipos()) {
            if (e instanceof EquipoFutbol) {
                lista.add((EquipoFutbol) e);
            }
        }
        return lista;
    }

    public void agregarJugador(EquipoFutbol equipo, String nombre, String id, String posicion, int camiseta, boolean titular) {
        if (equipo == null) {
            throw new IllegalArgumentException("Primero selecciona un equipo");
        }
        torneo.agregarJugador(equipo, new JugadorFutbol(nombre.trim(), id.trim(), posicion, camiseta, titular));
        guardar();
    }

    // ---------- Fixture, resultados y eventos ----------

    public boolean fixtureGenerado() {
        return !torneo.getPartidos().isEmpty();
    }

    public void generarFixture() {
        torneo.crearLlaves();
        guardar();
    }

    public ArrayList<PartidoFutbol> getPartidos() {
        return torneo.getPartidos();
    }

    public void registrarResultado(int indicePartido, int golesA, int golesB) {
        torneo.registrarResultado(indicePartido, golesA, golesB);
        guardar();
    }

    /** Registra la tanda de penales de un partido que termino empatado. */
    public void registrarPenales(int indicePartido, int penalesA, int penalesB) {
        PartidoFutbol partido = partidoEn(indicePartido);
        partido.registrarPenales(penalesA, penalesB);
        guardar();
    }

    public void agregarEvento(int indicePartido, EventoPartido.Tipo tipo, JugadorFutbol jugador, int minuto) {
        partidoEn(indicePartido).agregarEvento(new EventoPartido(tipo, jugador, minuto));
        guardar();
    }

    /** Quita un evento del partido (y devuelve las estadisticas del jugador a su valor anterior). */
    public void quitarEvento(int indicePartido, EventoPartido evento) {
        if (evento == null) {
            throw new IllegalArgumentException("Selecciona un evento de la lista");
        }
        partidoEn(indicePartido).quitarEvento(evento);
        guardar();
    }

    private PartidoFutbol partidoEn(int indicePartido) {
        ArrayList<PartidoFutbol> partidos = torneo.getPartidos();
        if (indicePartido < 0 || indicePartido >= partidos.size()) {
            throw new IllegalArgumentException("Selecciona un partido");
        }
        return partidos.get(indicePartido);
    }

    // ---------- Tablas ----------

    public ArrayList<FilaPosicionFutbol> getTabla() {
        return torneo.calcularTabla();
    }

    /** Jugadores con al menos un gol, de mayor a menor (desempate por nombre). */
    public ArrayList<FilaGoleadorFutbol> getGoleadores() {
        ArrayList<FilaGoleadorFutbol> lista = new ArrayList<>();
        for (EquipoFutbol e : getEquipos()) {
            for (JugadorFutbol j : e.getPlantel()) {
                if (j.getGoles() > 0) {
                    lista.add(new FilaGoleadorFutbol(e.getNombre(), j));
                }
            }
        }
        lista.sort(Comparator.comparingInt(FilaGoleadorFutbol::getGoles).reversed()
                .thenComparing(f -> f.getJugador().getNombre()));
        return lista;
    }

    // ---------- Utilidad para probar la GUI ----------

    /** Genera 4 facultades de la UNSA con 11 jugadores cada una (camisetas 1 a 11). */
    public void cargarDatosEjemplo() {
        String[] facultades = {"Ing. Sistemas", "Ing. Mecánica", "Derecho", "Medicina"};
        String[] siglas = {"SIS", "MEC", "DER", "MED"};
        String[] posiciones = {
            "Portero", "Defensa", "Defensa", "Defensa", "Defensa",
            "Mediocampista", "Mediocampista", "Mediocampista",
            "Delantero", "Delantero", "Delantero"
        };
        for (int t = 0; t < facultades.length; t++) {
            EquipoFutbol equipo = new EquipoFutbol(facultades[t], t + 1, 80 - t * 5);
            for (int i = 0; i < posiciones.length; i++) {
                equipo.addJugador(new JugadorFutbol(
                        posiciones[i] + " " + siglas[t] + " " + (i + 1),
                        siglas[t] + "-" + String.format("%02d", i + 1),
                        posiciones[i], i + 1, true));
            }
            torneo.registrarEquipoExistente(equipo);
        }
        guardar();
    }
}