package controller;
import java.util.ArrayList;
import model.Equipo;
import model.voley.PartidoVoley;
import model.voley.TorneoVoley;

public class VoleyController {
    private TorneoVoley torneo;

    public VoleyController() {
        this.torneo = new TorneoVoley("Copa Voley UNSA 2026");
    }

    public String registrarEquipo(String nombre, String rankingTxt, String fuerzaTxt) {
        if (nombre.equals("") || rankingTxt.equals("") || fuerzaTxt.equals("")) {
            return "Completa todos los campos.";
        }
        try {
            int ranking = Integer.parseInt(rankingTxt);
            int fuerza = Integer.parseInt(fuerzaTxt);
            Equipo nuevo = new Equipo(nombre, ranking, fuerza);
            torneo.registrarEquipoExistente(nuevo);
            return "OK";
        } catch (NumberFormatException ex) {
            return "Ranking y fuerza deben ser números enteros.";
        }
    }

    public String buscarEquipo(String nombre) {
        if (nombre.equals("")) {
            return "Ingresa el nombre del equipo a buscar.";
        }
        Equipo encontrado = torneo.buscarEquipoPorNombre(nombre);
        if (encontrado == null) {
            return "No se encontró el equipo: " + nombre;
        }
        return "Equipo encontrado:\nNombre: " + encontrado.getNombre()
                + "\nRanking: " + encontrado.getRanking()
                + "\nFuerza: " + encontrado.getFuerza();
    }

    public ArrayList<String[]> obtenerFilasEquipos() {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        ArrayList<Equipo> lista = torneo.getEquipos();
        for (int i = 0; i < lista.size(); i++) {
            Equipo eq = lista.get(i);
            String[] fila = {
                eq.getNombre(),
                "" + eq.getRanking(),
                "" + eq.getFuerza()
            };
            filas.add(fila);
        }
        return filas;
    }

    public String generarLlaves() {
        boolean ok = torneo.generarLlavesAleatorias();
        if (!ok) {
            return "Se necesitan al menos 2 equipos para generar llaves.";
        }
        return "OK";
    }

    public ArrayList<String[]> obtenerFilasLlaves() {
        ArrayList<String[]> filas = new ArrayList<String[]>();
        ArrayList<PartidoVoley> llaves = torneo.getLlaves();
        for (int i = 0; i < llaves.size(); i++) {
            PartidoVoley p = llaves.get(i);
            String ganador = "Pendiente";
            if (p.getGanador() != null) {
                ganador = p.getGanador().getNombre();
            }
            String[] fila = {
                "" + (i + 1),
                p.getEquipoA().getNombre(),
                p.getEquipoB().getNombre(),
                p.getSetsGanadosA() + " - " + p.getSetsGanadosB(),
                ganador
            };
            filas.add(fila);
        }
        return filas;
    }

    public String registrarMarcador(String numPartidoTxt, String setsATxt, String setsBTxt) {
        if (numPartidoTxt.equals("") || setsATxt.equals("") || setsBTxt.equals("")) {
            return "Completa todos los campos del partido.";
        }
        try {
            int num = Integer.parseInt(numPartidoTxt) - 1;
            int setsA = Integer.parseInt(setsATxt);
            int setsB = Integer.parseInt(setsBTxt);
            ArrayList<PartidoVoley> llaves = torneo.getLlaves();
            if (num < 0 || num >= llaves.size()) {
                return "Número de partido inválido.";
            }
            if (setsA < 0 || setsB < 0 || setsA > 3 || setsB > 3) {
                return "Los sets deben estar entre 0 y 3.";
            }
            llaves.get(num).registrarMarcador(setsA, setsB);
            return "OK";
        } catch (NumberFormatException ex) {
            return "Ingresa solo números enteros.";
        }
    }

    public void guardarDatos() {
        torneo.guardarArchivo();
    }

    public String getRutaArchivo() {
        return torneo.getRutaArchivo();
    }
}