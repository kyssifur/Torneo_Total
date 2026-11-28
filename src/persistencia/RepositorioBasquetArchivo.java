package persistencia;

import model.Equipo;
import model.Jugador;
import model.basquet.PartidoBasquet;
import model.basquet.TorneoBasquet;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RepositorioBasquetArchivo implements Repositorio {
    private static final String DEPORTE = "basquet";
    private TorneoBasquet torneo;
    private ArrayList<Jugador> bolsaJugadores;

    // CONSTRUCTOR CON 2 PARÁMETROS (Torneo y Bolsa)
    public RepositorioBasquetArchivo(TorneoBasquet torneo, ArrayList<Jugador> bolsaJugadores) {
        this.torneo = torneo;
        this.bolsaJugadores = bolsaJugadores;
    }

    @Override
    public void guardar() {
        Path carpeta = ArchivosCsv.carpetaDeporte(DEPORTE);

        // 1. Guardar Equipos
        Path archivoEquipos = carpeta.resolve("equipos.csv");
        String[] headerEquipos = {"Nombre", "Ranking", "Fuerza"};
        List<String[]> filasEquipos = new ArrayList<>();
        for (Equipo eq : torneo.getEquipos()) {
            filasEquipos.add(new String[]{
                eq.getNombre(), 
                String.valueOf(eq.getRanking()), 
                String.valueOf(eq.getFuerza())
            });
        }
        ArchivosCsv.escribir(archivoEquipos, headerEquipos, filasEquipos);

        // 2. Guardar Partidos / Llaves
        Path archivoPartidos = carpeta.resolve("partidos.csv");
        String[] headerPartidos = {"EquipoA", "EquipoB", "PuntosA", "PuntosB", "Ganador"};
        List<String[]> filasPartidos = new ArrayList<>();
        for (PartidoBasquet p : torneo.getLlaves()) {
            String nombreGanador = (p.getGanador() != null) ? p.getGanador().getNombre() : "";
            filasPartidos.add(new String[]{
                p.getEquipoA().getNombre(),
                p.getEquipoB().getNombre(),
                String.valueOf(p.getPuntosA()),
                String.valueOf(p.getPuntosB()),
                nombreGanador
            });
        }
        ArchivosCsv.escribir(archivoPartidos, headerPartidos, filasPartidos);

        // 3. Guardar Bolsa de Jugadores
        Path archivoJugadores = carpeta.resolve("jugadores.csv");
        String[] headerJugadores = {"Nombre", "Ranking", "Fuerza"};
        List<String[]> filasJugadores = new ArrayList<>();
        if (bolsaJugadores != null) {
            for (Jugador j : bolsaJugadores) {
                filasJugadores.add(new String[]{
                    j.getNombre(),
                    String.valueOf(j.getRanking()),
                    String.valueOf(j.getFuerza())
                });
            }
        }
        ArchivosCsv.escribir(archivoJugadores, headerJugadores, filasJugadores);
    }

    @Override
    public void cargar() {
        Path carpeta = ArchivosCsv.carpetaDeporte(DEPORTE);

        // 1. Cargar Equipos
        Path archivoEquipos = carpeta.resolve("equipos.csv");
        List<String[]> filasEquipos = ArchivosCsv.leer(archivoEquipos);
        for (String[] fila : filasEquipos) {
            ArchivosCsv.exigirColumnas(fila, 3, "equipos.csv");
            Equipo eq = new Equipo(fila[0], ArchivosCsv.entero(fila[1], "equipos.csv", "Ranking"), ArchivosCsv.entero(fila[2], "equipos.csv", "Fuerza"));
            torneo.registrarEquipoExistente(eq);
        }

        // 2. Cargar Bolsa de Jugadores
        Path archivoJugadores = carpeta.resolve("jugadores.csv");
        List<String[]> filasJugadores = ArchivosCsv.leer(archivoJugadores);
        if (bolsaJugadores != null) {
            bolsaJugadores.clear();
            for (String[] fila : filasJugadores) {
                ArchivosCsv.exigirColumnas(fila, 3, "jugadores.csv");
                Jugador j = new Jugador(fila[0], ArchivosCsv.entero(fila[1], "jugadores.csv", "Ranking"), ArchivosCsv.entero(fila[2], "jugadores.csv", "Fuerza"));
                bolsaJugadores.add(j);
            }
        }
    }
}