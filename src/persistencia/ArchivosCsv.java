package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidades para leer y escribir archivos CSV (texto separado por comas, UTF-8).
 * CODIGO COMPARTIDO: lo usan los repositorios de todos los deportes.
 *
 * Reglas del formato:
 *  - La primera linea es el encabezado con los nombres de las columnas.
 *  - Un campo que contiene coma o comillas se escribe entre comillas ("") y las
 *    comillas internas se duplican.
 *  - Los saltos de linea dentro de un campo se reemplazan por un espacio.
 */
public final class ArchivosCsv {

    /** Carpeta raiz de la "base de datos local", relativa a donde se ejecuta el programa. */
    public static final String CARPETA_DATOS = "datos";

    private ArchivosCsv() {
    }

    // ------------------------------------------------------------------ carpetas

    /** Devuelve datos/<deporte>, creandola si no existe. */
    public static Path carpetaDeporte(String deporte) {
        Path carpeta = Paths.get(CARPETA_DATOS, deporte);
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo crear la carpeta " + carpeta, e);
        }
        return carpeta;
    }

    // ------------------------------------------------------------------ lectura

    /**
     * Lee un CSV y devuelve sus filas (sin el encabezado ni las lineas vacias).
     * Si el archivo no existe devuelve una lista vacia.
     */
    public static List<String[]> leer(Path archivo) {
        List<String[]> filas = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return filas;
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo, e);
        }
        for (int i = 1; i < lineas.size(); i++) { // la linea 0 es el encabezado
            String linea = lineas.get(i);
            if (!linea.trim().isEmpty()) {
                filas.add(parsearLinea(linea));
            }
        }
        return filas;
    }

    /** Separa una linea CSV en sus campos respetando las comillas. */
    static String[] parsearLinea(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"'); // comilla escapada
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else if (c == '"') {
                entreComillas = true;
            } else if (c == ',') {
                campos.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString());
        return campos.toArray(new String[0]);
    }

    // ------------------------------------------------------------------ escritura

    /**
     * Escribe un CSV completo (encabezado + filas). Primero escribe en un archivo
     * temporal y luego lo reemplaza, asi un fallo a mitad de camino no deja el
     * archivo original danado.
     */
    public static void escribir(Path archivo, String[] encabezado, List<String[]> filas) {
        List<String> lineas = new ArrayList<>();
        lineas.add(unir(encabezado));
        for (String[] fila : filas) {
            lineas.add(unir(fila));
        }
        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try {
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el archivo " + archivo, e);
        }
    }

    private static String unir(String[] campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    static String escapar(String valor) {
        if (valor == null) {
            valor = "";
        }
        valor = valor.replace("\r", " ").replace("\n", " ");
        if (valor.contains(",") || valor.contains("\"")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

    // ------------------------------------------------------------------ conversiones

    /** Convierte un campo a entero, con un mensaje claro si el archivo esta danado. */
    public static int entero(String valor, String archivo, String columna) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new PersistenciaException("Dato invalido en " + archivo + ", columna '"
                    + columna + "': \"" + valor + "\" no es un numero entero.", e);
        }
    }

    /** Verifica que una fila tenga al menos el numero de columnas esperado. */
    public static void exigirColumnas(String[] fila, int esperadas, String archivo) {
        if (fila.length < esperadas) {
            throw new PersistenciaException("Fila incompleta en " + archivo + ": se esperaban "
                    + esperadas + " columnas y hay " + fila.length + ".");
        }
    }
}