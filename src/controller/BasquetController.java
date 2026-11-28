package controller;

import model.*;
import model.basquet.*;

import java.io.*;
import java.util.ArrayList;

public class BasquetController implements Serializable {
    private static final long serialVersionUID = 1L;

    private TorneoBasquet torneo;
    private ArrayList<Jugador> bolsaJugadores;

    public BasquetController(String nombreTorneo) {
        this.torneo = new TorneoBasquet(nombreTorneo);
        this.bolsaJugadores = new ArrayList<>();
    }

    public void handleAgregarEquipo(String nombre, int ranking, int fuerza) {
        Equipo eq = new Equipo(nombre, ranking, fuerza);
        torneo.registrarEquipoExistente(eq);
    }

    public void agregarJugadorABolsa(String nombre, int ranking, int fuerza) {
        Jugador j = new Jugador(nombre, ranking, fuerza);
        bolsaJugadores.add(j);
    }

    public String handleFormarEquipoConJugadores(String nombreEquipo) {
        return torneo.formarEquipoDesdeBolsa(bolsaJugadores, nombreEquipo);
    }

    public String handleCrearLlaves() {
        return torneo.crearLlaves();
    }

    public String handleGenerarSiguienteRonda() {
        return torneo.generarSiguienteRonda();
    }

    public PartidoBasquet obtenerSiguientePartidoPendiente() {
        for (PartidoBasquet p : torneo.getLlaves()) {
            if (p.getGanador() == null) {
                return p;
            }
        }
        return null;
    }

    public String obtenerEquiposTexto() {
        if (torneo.getEquipos().isEmpty()) {
            return "ℹ No hay equipos registrados todavía.\n";
        }
        StringBuilder sb = new StringBuilder("--- EQUIPOS INSCRITOS ---\n");
        for (Equipo eq : torneo.getEquipos()) {
            sb.append("• ").append(eq.getNombre()).append(" (Ranking: ").append(eq.getRanking()).append(")\n");
        }
        return sb.toString();
    }

    public String obtenerLlavesActualesTexto() {
        if (torneo.getLlaves().isEmpty()) {
            return "ℹ No hay llaves/enfrentamientos activos guardados.\n";
        }
        StringBuilder sb = new StringBuilder("--- LLAVES CARGADAS ---\n");
        for (PartidoBasquet p : torneo.getLlaves()) {
            String estado = (p.getGanador() != null) 
                ? " [Ganador: " + p.getGanador().getNombre() + "]" 
                : " [Pendiente por jugar]";
            sb.append("🏀 ").append(p.getEquipoA().getNombre())
              .append(" vs ").append(p.getEquipoB().getNombre())
              .append(estado).append("\n");
        }
        return sb.toString();
    }

    public String guardarDatosLocales(String rutaArchivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            oos.writeObject(this);
            return "✔ Datos guardados localmente con éxito en " + rutaArchivo;
        } catch (IOException e) {
            return "❌ Error al guardar los datos: " + e.getMessage();
        }
    }

    public String cargarDatosLocales(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return "- No se encontró ningún archivo de guardado previo.";
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
            BasquetController cargado = (BasquetController) ois.readObject();
            this.torneo = cargado.torneo;
            this.bolsaJugadores = cargado.bolsaJugadores;
            return "✔ Datos cargados con éxito desde " + rutaArchivo;
        } catch (IOException | ClassNotFoundException e) {
            return "❌ Error al cargar los datos: " + e.getMessage();
        }
    }

    public TorneoBasquet getTorneo() { return this.torneo; }
}