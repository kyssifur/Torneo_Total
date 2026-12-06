package controller;

import model.*;
import model.basquet.*;
import persistencia.Repositorio;
import persistencia.RepositorioBasquetArchivo;

import java.util.ArrayList;

public class BasquetController {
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
            return "- No hay equipos registrados todavía.\n";
        }
        StringBuilder sb = new StringBuilder("--- EQUIPOS INSCRITOS ---\n");
        for (Equipo eq : torneo.getEquipos()) {
            sb.append("• ").append(eq.getNombre()).append(" (Ranking: ").append(eq.getRanking()).append(")\n");
        }
        return sb.toString();
    }

    public String obtenerLlavesActualesTexto() {
        if (torneo.getLlaves().isEmpty()) {
            return "- No hay llaves/enfrentamientos activos guardados.\n";
        }
        StringBuilder sb = new StringBuilder("--- LLAVES CARGADAS ---\n");
        for (PartidoBasquet p : torneo.getLlaves()) {
            String ganadorNombre = (p.getGanador() != null) ? p.getGanador().getNombre() : "Por definir";
            String estado = (p.getGanador() != null) 
                ? " [Ganador: " + ganadorNombre + "]" 
                : " [Pendiente por jugar]";
            
            String eqB = (p.getEquipoB() != null) ? p.getEquipoB().getNombre() : "LIBRE";
            
            sb.append("🏀 ").append(p.getEquipoA().getNombre())
              .append(" vs ").append(eqB)
              .append(estado).append("\n");
        }
        return sb.toString();
    }

    public String guardarDatosLocales() {
        try {
            Repositorio repo = new RepositorioBasquetArchivo(torneo, bolsaJugadores);
            repo.guardar();
            return "✔ Datos y bolsa de jugadores guardados localmente en CSV (carpeta datos/basquet)";
        } catch (Exception e) {
            return "❌ Error al guardar los datos: " + e.getMessage();
        }
    }

    public String cargarDatosLocales() {
        try {
            Repositorio repo = new RepositorioBasquetArchivo(torneo, bolsaJugadores);
            repo.cargar();
            return "✔ Datos y bolsa de jugadores cargados con éxito desde la carpeta datos/basquet";
        } catch (Exception e) {
            return "❌ Error al cargar los datos: " + e.getMessage();
        }
    }

    public TorneoBasquet getTorneo() { 
        return this.torneo; 
    }
}