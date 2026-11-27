package controller;

import model.*;
import model.basquet.*;
import java.io.*;
import java.util.ArrayList;

public class BasquetController {
    private TorneoBasquet torneo;
    private ArrayList<Jugador> bolsaJugadoresGlobal;

    public BasquetController(String nombreTorneo) {
        this.torneo = new TorneoBasquet(nombreTorneo);
        this.bolsaJugadoresGlobal = new ArrayList<>();
    }

    public void agregarJugadorABolsa(String nombre, int ranking, int fuerza) {
        bolsaJugadoresGlobal.add(new Jugador(nombre, ranking, fuerza));
    }

    public void handleAgregarEquipo(String nombre, int ranking, int fuerza) {
        Equipo nuevoEquipo = new Equipo(nombre, ranking, fuerza);
        torneo.registrarEquipoExistente(nuevoEquipo);
    }

    public String handleFormarEquipoConJugadores(String nombreEquipo) {
        if (bolsaJugadoresGlobal.isEmpty()) {
            return "No hay jugadores en la bolsa. Registra jugadores primero.";
        }
        torneo.formarEquipoDesdeBolsa(bolsaJugadoresGlobal, nombreEquipo);
        return "✔ Equipo '" + nombreEquipo + "' generado con éxito desde la bolsa de jugadores.";
    }

    public String handleCrearLlaves() {
        return torneo.crearLlaves();
    }

    public String obtenerEquiposTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- EQUIPOS INSCRITOS (Total: ").append(torneo.getEquipos().size()).append(") ---\n");
        for (Equipo e : torneo.getEquipos()) {
            sb.append("- ").append(e.getNombre()).append(" (Fuerza: ").append(e.getFuerza()).append(")\n");
        }
        return sb.toString();
    }
    
    public TorneoBasquet getTorneo() {
        return torneo;
    }

    public String guardarDatosLocales(String rutaArchivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            oos.writeObject(this.torneo);
            oos.writeObject(this.bolsaJugadoresGlobal);
            return "✔ Datos del torneo y jugadores guardados localmente con éxito.";
        } catch (IOException e) {
            return "❌ Error al guardar datos: " + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    public String cargarDatosLocales(String rutaArchivo) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return "⚠ No se encontró ningún archivo guardado previamente.";
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            this.torneo = (TorneoBasquet) ois.readObject();
            this.bolsaJugadoresGlobal = (ArrayList<Jugador>) ois.readObject();
            return "✔ Datos cargados correctamente desde el almacenamiento local.";
        } catch (IOException | ClassNotFoundException e) {
            return "❌ Error al cargar datos: " + e.getMessage();
        }
    }
}