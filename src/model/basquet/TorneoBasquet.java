package model.basquet;

import model.*;
import java.io.Serializable;
import java.util.*;

public class TorneoBasquet extends TorneosEquipos implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private ArrayList<Equipo> equipos;
    private ArrayList<Object> grupos;
    private ArrayList<PartidoBasquet> llaves;
    private ArrayList<Equipo> equiposLibres;

    public TorneoBasquet(String nombre) {
        super();
        this.nombre = nombre;
        this.equipos = new ArrayList<>();
        this.grupos = new ArrayList<>();
        this.llaves = new ArrayList<>();
        this.equiposLibres = new ArrayList<>();
    }

    public void registrarEquipoExistente(Equipo equipo) {
        this.equipos.add(equipo);
    }

    /** Vacía equipos, llaves y equipos libres (se usa antes de cargar un torneo guardado). */
    public void limpiar() {
        equipos.clear();
        llaves.clear();
        equiposLibres.clear();
    }

    /** Reemplaza las llaves y los equipos libres por los de un torneo guardado. */
    public void restaurarLlaves(List<PartidoBasquet> partidos, List<Equipo> libres) {
        llaves.clear();
        llaves.addAll(partidos);
        equiposLibres.clear();
        equiposLibres.addAll(libres);
    }

    public String formarEquipoDesdeBolsa(ArrayList<Jugador> bolsaJugadores, String nombreEquipo) {
        final int MIN_JUGADORES = 5;

        if (bolsaJugadores.size() < MIN_JUGADORES) {
            return "- No hay suficientes jugadores en la bolsa. Se necesitan al menos " + MIN_JUGADORES +
                   " jugadores (actuales en bolsa: " + bolsaJugadores.size() + ").";
        }

        Equipo nuevo = new Equipo(nombreEquipo, equipos.size() + 1, 70);
        int asignados = 0;

        while (asignados < MIN_JUGADORES && !bolsaJugadores.isEmpty()) {
            nuevo.addJugador(bolsaJugadores.remove(0));
            asignados++;
        }

        this.equipos.add(nuevo);
        return "✔ Equipo '" + nombreEquipo + "' formado con éxito con " + asignados + " jugadores de la bolsa.";
    }

    public String crearLlaves() {
        this.llaves.clear();
        this.equiposLibres.clear();

        if (equipos.size() < 2) {
            return "- Se necesitan al menos 2 equipos inscritos para generar los enfrentamientos.\n";
        }

        ArrayList<Equipo> mezcla = new ArrayList<>(equipos);
        Collections.shuffle(mezcla);

        return armarPartidosDeLista(mezcla, "FASE 1: ENFRENTAMIENTOS GENERADOS");
    }

    public String generarSiguienteRonda() {
        ArrayList<Equipo> clasificados = new ArrayList<>();

        for (PartidoBasquet p : llaves) {
            if (p.getGanador() != null) {
                clasificados.add(p.getGanador());
            } else {
                return "- Aún hay partidos pendientes o en empate en la ronda actual.";
            }
        }

        clasificados.addAll(this.equiposLibres);
        this.equiposLibres.clear();

        if (clasificados.size() == 1) {
            return "¡TORNEO FINALIZADO! EL CAMPEÓN ES: " + clasificados.get(0).getNombre().toUpperCase() + " 🏆";
        }

        if (clasificados.size() < 2) {
            return "No hay suficientes equipos para continuar.";
        }

        this.llaves.clear();
        return armarPartidosDeLista(clasificados, "SIGUIENTE RONDA GENERADA");
    }

    private String armarPartidosDeLista(ArrayList<Equipo> participantes, String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- ").append(titulo).append(" ---\n");

        int total = participantes.size();
        int limite = total - (total % 2);

        for (int i = 0; i < limite; i += 2) {
            PartidoBasquet partido = new PartidoBasquet(participantes.get(i), participantes.get(i + 1));
            this.llaves.add(partido);
            sb.append("🏀 ").append(participantes.get(i).getNombre())
              .append(" vs ").append(participantes.get(i + 1).getNombre()).append("\n");
        }

        if (total % 2 != 0) {
            Equipo equipoLibre = participantes.get(total - 1);
            this.equiposLibres.add(equipoLibre);
            sb.append("⭐ El equipo ").append(equipoLibre.getNombre())
              .append(" pasa DIRECTO a la siguiente ronda por cantidad impar.\n");
        }

        return sb.toString();
    }

    public ArrayList<Equipo> getEquipos() { return this.equipos; }
    public ArrayList<PartidoBasquet> getLlaves() { return this.llaves; }
    public ArrayList<Equipo> getEquiposLibres() { return new ArrayList<>(this.equiposLibres); }
}