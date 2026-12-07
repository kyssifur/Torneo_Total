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
        if (torneo.buscarEquipoPorNombre(nombre) != null) {
            return "Ese equipo ya está registrado.";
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

    public String verEquipos() {
        return torneo.obtenerEquiposTexto();
    }

    public String generarLlaves() {
        boolean ok = torneo.generarLlavesAleatorias();
        if (!ok) {
            return "Se necesitan al menos 2 equipos para generar llaves.";
        }
        return "OK";
    }

    public String verLlaves() {
        return torneo.obtenerLlavesTexto();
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
            boolean valido = (setsA == 3 && setsB >= 0 && setsB < 3)
                        || (setsB == 3 && setsA >= 0 && setsA < 3);
            if (!valido) {
                return "El resultado debe ser 3-0, 3-1 o 3-2 (uno llega a 3 sets y el otro menos de 3).";
            }
            llaves.get(num).registrarMarcador(setsA, setsB);
            torneo.guardarLlavesArchivo();
            return "OK";
        } catch (NumberFormatException ex) {
            return "Ingresa solo números enteros.";
        }
    }

    public String simularPartido(String numPartidoTxt) {
        if (numPartidoTxt.equals("")) {
            return "Ingresa el número de partido a simular.";
        }
        try {
            int num = Integer.parseInt(numPartidoTxt) - 1;
            boolean ok = torneo.simularPartido(num);
            if (!ok) {
                return "Número de partido inválido.";
            }
            return "OK";
        } catch (NumberFormatException ex) {
            return "Ingresa un número entero válido.";
        }
    }

    public String simularTodos() {
        boolean ok = torneo.simularTodosLosPartidos();
        if (!ok) {
            return "Primero debes generar las llaves en la pestaña Llaves.";
        }
        return "OK";
    }

    public void guardarDatos() {
        torneo.guardarArchivo();
        torneo.guardarLlavesArchivo();
    }

    public String getRutaArchivo() {
        return torneo.getRutaArchivo();
    }
    public ArrayList<Equipo> getEquipos() {
        return torneo.getEquipos();
    }

    public ArrayList<PartidoVoley> getPartidos() {
        return new ArrayList<PartidoVoley>(torneo.getLlaves());
    }

    /** Nombre del equipo que pasa directo (BYE) por cantidad impar, o null si no hay. */
    public String getNombreEquipoLibre() {
        return torneo.getEquipoLibre() == null ? null : torneo.getEquipoLibre().getNombre();
    }

    public String getNombreTorneo() {
        return torneo.getNombre();
    }
}