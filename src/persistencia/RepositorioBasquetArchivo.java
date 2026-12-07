package persistencia;

import model.Equipo;
import model.Jugador;
import model.basquet.PartidoBasquet;
import model.basquet.TorneoBasquet;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RepositorioBasquetArchivo implements Repositorio {
    private static final String DEPORTE = "basquet";
    private final TorneoBasquet torneo;
    private final ArrayList<Jugador> bolsaJugadores;

    public RepositorioBasquetArchivo(TorneoBasquet torneo, ArrayList<Jugador> bolsaJugadores) {
        this.torneo = torneo;
        this.bolsaJugadores = bolsaJugadores;
    }

    @Override
    public void guardar() {
        Path carpeta = ArchivosCsv.carpetaDeporte(DEPORTE);

        List<String[]> equipos = new ArrayList<>();
        List<String[]> plantillas = new ArrayList<>();
        for (Equipo eq : torneo.getEquipos()) {
            equipos.add(new String[]{eq.getNombre(), String.valueOf(eq.getRanking()), String.valueOf(eq.getFuerza())});
            for (Jugador j : eq.getJugadores()) {
                plantillas.add(new String[]{eq.getNombre(), j.getNombre(),
                    String.valueOf(j.getRanking()), String.valueOf(j.getFuerza())});
            }
        }
        ArchivosCsv.escribir(carpeta.resolve("equipos.csv"), new String[]{"Nombre", "Ranking", "Fuerza"}, equipos);
        ArchivosCsv.escribir(carpeta.resolve("plantillas.csv"),
            new String[]{"Equipo", "Nombre", "Ranking", "Fuerza"}, plantillas);

        List<String[]> partidos = new ArrayList<>();
        for (PartidoBasquet p : torneo.getLlaves()) {
            partidos.add(new String[]{
                p.getEquipoA().getNombre(), p.getEquipoB().getNombre(),
                String.valueOf(p.getPuntosA()), String.valueOf(p.getPuntosB()),
                p.getGanador() != null ? p.getGanador().getNombre() : "",
                String.valueOf(p.isFinalizado())});
        }
        ArchivosCsv.escribir(carpeta.resolve("partidos.csv"),
            new String[]{"EquipoA", "EquipoB", "PuntosA", "PuntosB", "Ganador", "Finalizado"}, partidos);

        List<String[]> libres = new ArrayList<>();
        for (Equipo eq : torneo.getEquiposLibres()) libres.add(new String[]{eq.getNombre()});
        ArchivosCsv.escribir(carpeta.resolve("libres.csv"), new String[]{"Nombre"}, libres);

        List<String[]> bolsa = new ArrayList<>();
        if (bolsaJugadores != null) {
            for (Jugador j : bolsaJugadores) {
                bolsa.add(new String[]{j.getNombre(), String.valueOf(j.getRanking()), String.valueOf(j.getFuerza())});
            }
        }
        ArchivosCsv.escribir(carpeta.resolve("jugadores.csv"), new String[]{"Nombre", "Ranking", "Fuerza"}, bolsa);
    }

    @Override
    public void cargar() {
        Path carpeta = ArchivosCsv.carpetaDeporte(DEPORTE);

        // Se arma todo aparte y solo al final reemplaza al torneo: si algo falla no se pierde lo actual.
        Path archivoEquipos = carpeta.resolve("equipos.csv");
        if (Files.exists(archivoEquipos)) {
            Map<String, Equipo> porNombre = new LinkedHashMap<>();
            for (String[] f : ArchivosCsv.leer(archivoEquipos)) {
                ArchivosCsv.exigirColumnas(f, 3, "equipos.csv");
                porNombre.put(f[0], new Equipo(f[0],
                    ArchivosCsv.entero(f[1], "equipos.csv", "Ranking"),
                    ArchivosCsv.entero(f[2], "equipos.csv", "Fuerza")));
            }

            for (String[] f : ArchivosCsv.leer(carpeta.resolve("plantillas.csv"))) {
                ArchivosCsv.exigirColumnas(f, 4, "plantillas.csv");
                buscar(porNombre, f[0], "plantillas.csv").addJugador(new Jugador(f[1],
                    ArchivosCsv.entero(f[2], "plantillas.csv", "Ranking"),
                    ArchivosCsv.entero(f[3], "plantillas.csv", "Fuerza")));
            }

            List<PartidoBasquet> partidos = new ArrayList<>();
            for (String[] f : ArchivosCsv.leer(carpeta.resolve("partidos.csv"))) {
                ArchivosCsv.exigirColumnas(f, 5, "partidos.csv");
                PartidoBasquet p = new PartidoBasquet(
                    buscar(porNombre, f[0], "partidos.csv"), buscar(porNombre, f[1], "partidos.csv"));
                boolean fin = f.length >= 6 ? Boolean.parseBoolean(f[5].trim()) : !f[4].trim().isEmpty();
                p.restaurar(ArchivosCsv.entero(f[2], "partidos.csv", "PuntosA"),
                            ArchivosCsv.entero(f[3], "partidos.csv", "PuntosB"), fin);
                partidos.add(p);
            }

            List<Equipo> libres = new ArrayList<>();
            for (String[] f : ArchivosCsv.leer(carpeta.resolve("libres.csv"))) {
                ArchivosCsv.exigirColumnas(f, 1, "libres.csv");
                libres.add(buscar(porNombre, f[0], "libres.csv"));
            }

            torneo.limpiar();
            for (Equipo eq : porNombre.values()) torneo.registrarEquipoExistente(eq);
            torneo.restaurarLlaves(partidos, libres);
        }

        List<String[]> filasJugadores = ArchivosCsv.leer(carpeta.resolve("jugadores.csv"));
        if (bolsaJugadores != null) {
            bolsaJugadores.clear();
            for (String[] f : filasJugadores) {
                ArchivosCsv.exigirColumnas(f, 3, "jugadores.csv");
                bolsaJugadores.add(new Jugador(f[0],
                    ArchivosCsv.entero(f[1], "jugadores.csv", "Ranking"),
                    ArchivosCsv.entero(f[2], "jugadores.csv", "Fuerza")));
            }
        }
    }

    private static Equipo buscar(Map<String, Equipo> porNombre, String nombre, String archivo) {
        Equipo e = porNombre.get(nombre);
        if (e == null) {
            throw new PersistenciaException("En " + archivo + " aparece el equipo \"" + nombre
                + "\", que no existe en equipos.csv.");
        }
        return e;
    }
}