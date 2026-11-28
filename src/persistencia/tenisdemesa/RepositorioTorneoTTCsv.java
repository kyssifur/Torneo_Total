package persistencia.tenisdemesa;

import model.tenisdemesa.TorneosIndividual;
import persistencia.ArchivosCsv;
import persistencia.PersistenciaException;
import persistencia.tenisdemesa.MapeadorTorneoTT.Tabla;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Cada torneo vive en datos/tenisdemesa/torneo_ID/. No hay índice central: la lista se obtiene
 * leyendo el torneo.csv de cada carpeta, así nunca queda desincronizada.
 *
 * Una carpeta se escribe completa como ".nuevo" y solo entonces reemplaza a la anterior,
 * que se conserva como ".anterior" mientras dura el cambio.
 */
public class RepositorioTorneoTTCsv implements RepositorioTorneoTT {
    private static final Pattern CARPETA = Pattern.compile("torneo_([1-9]\\d{0,8})");
    private static final Pattern RESPALDO = Pattern.compile("(torneo_[1-9]\\d{0,8})\\.anterior");
    private static final String SECUENCIA = "secuencia.csv";

    private final Path raiz;
    private final List<String> advertencias = new ArrayList<>();

    public RepositorioTorneoTTCsv() {
        this(ArchivosCsv.carpetaDeporte("tenisdemesa"));
    }

    public RepositorioTorneoTTCsv(Path raiz) {
        this.raiz = raiz;
        try {
            Files.createDirectories(raiz);
            recuperarGuardadosInterrumpidos();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo preparar la carpeta " + raiz, e);
        }
    }

    @Override
    public int crear(TorneosIndividual contenedor) {
        int idAnterior = contenedor.getIdTorneo();
        int id = siguienteId();
        contenedor.setIdTorneo(id);
        try {
            ArchivosCsv.escribir(raiz.resolve(SECUENCIA), new String[]{"ultimo_id"},
                Collections.singletonList(new String[]{String.valueOf(id)}));
            escribir(contenedor);
        } catch (PersistenciaException e) {
            contenedor.setIdTorneo(idAnterior);
            throw e;
        }
        return id;
    }

    @Override
    public void actualizar(TorneosIndividual contenedor) {
        exigirExistente(contenedor.getIdTorneo());
        escribir(contenedor);
    }

    @Override
    public TorneosIndividual cargar(int id) {
        Path carpeta = exigirExistente(id);
        Map<Tabla, List<String[]>> datos = new EnumMap<>(Tabla.class);
        for (Tabla tabla : Tabla.values()) datos.put(tabla, leer(carpeta, tabla));
        TorneosIndividual contenedor = MapeadorTorneoTT.aTorneo(datos);
        if (contenedor.getIdTorneo() != id) {
            throw new PersistenciaException("El ID de torneo.csv no coincide con la carpeta " + carpeta);
        }
        return contenedor;
    }

    @Override
    public void eliminar(int id) {
        Path carpeta = exigirExistente(id);
        Path descartada = raiz.resolve(carpeta.getFileName() + ".eliminado");
        try {
            borrar(raiz.resolve(carpeta.getFileName() + ".anterior"));   // evita que la recuperación lo reviva
            borrar(descartada);
            Files.move(carpeta, descartada);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo eliminar el torneo #" + id
                + ". Cierra los archivos CSV abiertos en otros programas.", e);
        }
        borrarSiSePuede(descartada);
    }

    @Override
    public List<ResumenTorneo> listar() {
        advertencias.clear();
        List<ResumenTorneo> torneos = new ArrayList<>();
        for (Map.Entry<Integer, Path> entrada : carpetas().entrySet()) {
            try {
                ResumenTorneo resumen = MapeadorTorneoTT.aResumen(leer(entrada.getValue(), Tabla.TORNEO));
                if (resumen.getId() != entrada.getKey()) {
                    throw new PersistenciaException("El ID no coincide con el nombre de la carpeta.");
                }
                torneos.add(resumen);
            } catch (PersistenciaException e) {
                advertencias.add(entrada.getValue().getFileName() + ": " + e.getMessage());
            }
        }
        torneos.sort(Comparator.comparingInt(ResumenTorneo::getId).reversed());
        return torneos;
    }

    @Override
    public List<String> getAdvertencias() {
        return new ArrayList<>(advertencias);
    }

    // ------------------------------------------------------------------ archivos
    private void escribir(TorneosIndividual contenedor) {
        Path destino = carpetaDe(contenedor.getIdTorneo());
        Path nueva = raiz.resolve(destino.getFileName() + ".nuevo");
        Path respaldo = raiz.resolve(destino.getFileName() + ".anterior");
        try {
            borrar(nueva);
            Files.createDirectory(nueva);
            for (Map.Entry<Tabla, List<String[]>> e : MapeadorTorneoTT.aFilas(contenedor).entrySet()) {
                ArchivosCsv.escribir(nueva.resolve(e.getKey().archivo), e.getKey().columnas, e.getValue());
            }
            borrar(respaldo);
            if (Files.exists(destino)) Files.move(destino, respaldo);
            try {
                Files.move(nueva, destino);
            } catch (IOException fallo) {
                if (Files.exists(respaldo)) Files.move(respaldo, destino);
                throw fallo;
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el torneo en " + destino
                + ". Cierra los archivos CSV abiertos en otros programas.", e);
        }
        borrarSiSePuede(respaldo);
    }

    /** ArchivosCsv devuelve una lista vacía si el archivo falta; aquí eso es un torneo dañado. */
    private List<String[]> leer(Path carpeta, Tabla tabla) {
        Path archivo = carpeta.resolve(tabla.archivo);
        if (!Files.isRegularFile(archivo)) {
            throw new PersistenciaException("Falta el archivo " + archivo);
        }
        return ArchivosCsv.leer(archivo);
    }

    private void recuperarGuardadosInterrumpidos() throws IOException {
        for (Path respaldo : subcarpetas()) {
            Matcher m = RESPALDO.matcher(respaldo.getFileName().toString());
            if (m.matches() && !Files.exists(raiz.resolve(m.group(1)))) {
                Files.move(respaldo, raiz.resolve(m.group(1)));
            }
        }
    }

    private int siguienteId() {
        int ultimo = carpetas().keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (String[] fila : ArchivosCsv.leer(raiz.resolve(SECUENCIA))) {
            ultimo = Math.max(ultimo, ArchivosCsv.entero(fila[0], SECUENCIA, "ultimo_id"));
        }
        return ultimo + 1;
    }

    private Map<Integer, Path> carpetas() {
        Map<Integer, Path> carpetas = new TreeMap<>();
        try {
            for (Path p : subcarpetas()) {
                Matcher m = CARPETA.matcher(p.getFileName().toString());
                if (m.matches()) carpetas.put(Integer.parseInt(m.group(1)), p);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo recorrer la carpeta " + raiz, e);
        }
        return carpetas;
    }

    private List<Path> subcarpetas() throws IOException {
        try (Stream<Path> hijos = Files.list(raiz)) {
            return hijos.filter(Files::isDirectory).collect(Collectors.toList());
        }
    }

    private Path carpetaDe(int id) {
        return raiz.resolve("torneo_" + id);
    }

    private Path exigirExistente(int id) {
        Path carpeta = carpetaDe(id);
        if (!Files.isDirectory(carpeta)) {
            throw new PersistenciaException("No existe el torneo #" + id + ".");
        }
        return carpeta;
    }

    /** Las carpetas de torneo no tienen subcarpetas, así que no hace falta borrar en forma recursiva. */
    private static void borrar(Path carpeta) throws IOException {
        if (!Files.exists(carpeta)) return;
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta)) {
            for (Path archivo : archivos) Files.delete(archivo);
        }
        Files.delete(carpeta);
    }

    private static void borrarSiSePuede(Path carpeta) {
        try {
            borrar(carpeta);
        } catch (IOException e) {
            // El cambio ya está aplicado y los listados ignoran las carpetas sobrantes.
        }
    }
}
