package model.voley;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import model.Equipo;
import model.Grupo;
import model.Jugador;

public class TorneoVoley {
    private String nombre;
    private ArrayList<Equipo> equipos;
    private ArrayList<Grupo> grupos;
    private ArrayList<PartidoVoley> llaves;
    private Equipo equipoLibre;   // equipo que pasa directo (BYE) cuando la cantidad es impar
    private String rutaArchivo;
    private String rutaLlaves;

    public TorneoVoley(String nombre) {
        this.nombre = nombre;
        this.equipos = new ArrayList<Equipo>();
        this.grupos = new ArrayList<Grupo>();
        this.llaves = new ArrayList<PartidoVoley>();
        this.rutaArchivo = "datos/voley/voley.csv";
        this.rutaLlaves = "datos/voley/llaves_voley.csv";
        cargarArchivo();
        cargarLlavesArchivo();
    }

    public void registrarEquipoExistente(Equipo eq) {
        if (buscarEquipoPorNombre(eq.getNombre()) == null) {
            this.equipos.add(eq);
            guardarArchivo();
        }
    }

    public void formarEquipo(String nombreEquipo, int ranking, int fuerza, ArrayList<Jugador> jugadores) {
        if (buscarEquipoPorNombre(nombreEquipo) == null) {
            Equipo nuevoEquipo = new Equipo(nombreEquipo, ranking, fuerza);
            for (int i = 0; i < jugadores.size(); i++) {
                nuevoEquipo.addJugador(jugadores.get(i));
            }
            this.equipos.add(nuevoEquipo);
            guardarArchivo();
        }
    }

    public void crearGrupo(Grupo grupo) {
        this.grupos.add(grupo);
    }

    public void crearLlaves(PartidoVoley partido) {
        this.llaves.add(partido);
    }

    public ArrayList<PartidoVoley> getLlaves() {
        return llaves;
    }

    /** Equipo que pasa directo por cantidad impar, o null si no hay. */
    public Equipo getEquipoLibre() {
        return equipoLibre;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }
    public ArrayList<Equipo> getEquipos() {
        return new ArrayList<Equipo>(equipos);
    }

    public String getNombre() {
        return nombre;
    }

    public Equipo buscarEquipoPorNombre(String nombreBuscado) {
        for (int i = 0; i < equipos.size(); i++) {
            if (equipos.get(i).getNombre().equalsIgnoreCase(nombreBuscado)) {
                return equipos.get(i);
            }
        }
        return null;
    }

    public String obtenerEquiposTexto() {
        if (equipos.size() == 0) {
            return "No hay equipos registrados.";
        }
        String texto = "NOMBRE\t\tRANKING\tFUERZA\n";
        texto += "----------------------------------------------------\n";
        for (int i = 0; i < equipos.size(); i++) {
            Equipo eq = equipos.get(i);
            texto += eq.getNombre() + "\t\t" + eq.getRanking() + "\t" + eq.getFuerza() + "\n";
        }
        return texto;
    }

    public boolean generarLlavesAleatorias() {
        if (equipos.size() < 2) {
            return false;
        }
        ArrayList<Equipo> copia = new ArrayList<Equipo>();
        for (int i = 0; i < equipos.size(); i++) {
            copia.add(equipos.get(i));
        }
        this.llaves.clear();
        this.equipoLibre = null;

        while (copia.size() >= 2) {
            int idxA = (int) (Math.random() * copia.size());
            Equipo eqA = copia.remove(idxA);
            int idxB = (int) (Math.random() * copia.size());
            Equipo eqB = copia.remove(idxB);
            PartidoVoley partido = new PartidoVoley(eqA, eqB);
            this.llaves.add(partido);
        }
        if (!copia.isEmpty()) {
            this.equipoLibre = copia.get(0);   // cantidad impar: este equipo pasa directo
        }
        guardarLlavesArchivo();
        return true;
    }

    public boolean simularPartido(int indice) {
        if (indice < 0 || indice >= llaves.size()) {
            return false;
        }
        llaves.get(indice).simularPartido();
        guardarLlavesArchivo();
        return true;
    }

    public boolean simularTodosLosPartidos() {
        if (llaves.size() == 0) {
            return false;
        }
        for (int i = 0; i < llaves.size(); i++) {
            llaves.get(i).simularPartido();
        }
        guardarLlavesArchivo();
        return true;
    }

    public String obtenerLlavesTexto() {
        if (llaves.size() == 0) {
            return "No hay llaves generadas.";
        }
        String texto = "N°\tENFRENTAMIENTO\t\tSETS\tGANADOR\t\tPUNTOS POR SET\n";
        texto += "-----------------------------------------------------------------------------------------------------\n";
        for (int i = 0; i < llaves.size(); i++) {
            PartidoVoley p = llaves.get(i);
            String ganador = "Pendiente";
            if (p.getGanador() != null) {
                ganador = p.getGanador().getNombre();
            }
            texto += (i + 1) + "\t" + p.getEquipoA().getNombre() + " vs " + p.getEquipoB().getNombre()
                    + "\t" + p.getSetsGanadosA() + " - " + p.getSetsGanadosB()
                    + "\t" + ganador + "\t\t" + p.getDetalleSets() + "\n";
        }
        if (equipoLibre != null) {
            texto += "\nBYE: " + equipoLibre.getNombre() + " pasa directo\n";
        }
        return texto;
    }

    public void guardarArchivo() {
        try {
            File carpeta = new File("datos/voley");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }
            PrintWriter fileOut = new PrintWriter(rutaArchivo);
            for (int i = 0; i < equipos.size(); i++) {
                Equipo eq = equipos.get(i);
                fileOut.println(eq.getNombre() + "," + eq.getRanking() + "," + eq.getFuerza());
            }
            fileOut.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void cargarArchivo() {
        try {
            Scanner fileIn = new Scanner(new FileReader(rutaArchivo));
            while (fileIn.hasNextLine()) {
                String linea = fileIn.nextLine();
                String[] partes = linea.split(",");
                if (partes.length == 3) {
                    String nombreEq = partes[0];
                    int ranking = Integer.parseInt(partes[1]);
                    int fuerza = Integer.parseInt(partes[2]);
                    if (buscarEquipoPorNombre(nombreEq) == null) {
                        this.equipos.add(new Equipo(nombreEq, ranking, fuerza));
                    }
                }
            }
            fileIn.close();
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado, se creará uno nuevo al guardar.");
        } catch (NumberFormatException e) {
            System.out.println("Error de formato: " + e.getMessage());
        }
    }

    public void guardarLlavesArchivo() {
        try {
            File carpeta = new File("datos/voley");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }
            PrintWriter fileOut = new PrintWriter(rutaLlaves);
            for (int i = 0; i < llaves.size(); i++) {
                PartidoVoley p = llaves.get(i);
                fileOut.println(p.getEquipoA().getNombre() + "," + p.getEquipoB().getNombre()
                        + "," + p.getSetsGanadosA() + "," + p.getSetsGanadosB()
                        + "," + p.getDetalleSets());
            }
            if (equipoLibre != null) {
                fileOut.println("BYE," + equipoLibre.getNombre());
            }
            fileOut.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void cargarLlavesArchivo() {
        try {
            Scanner fileIn = new Scanner(new FileReader(rutaLlaves));
            while (fileIn.hasNextLine()) {
                String linea = fileIn.nextLine();
                if (linea.startsWith("BYE,")) {
                    this.equipoLibre = buscarEquipoPorNombre(linea.substring(4));
                    continue;
                }
                String[] partes = linea.split(",");
                if (partes.length >= 4) {
                    Equipo eqA = buscarEquipoPorNombre(partes[0]);
                    Equipo eqB = buscarEquipoPorNombre(partes[1]);
                    if (eqA != null && eqB != null) {
                        PartidoVoley p = new PartidoVoley(eqA, eqB);
                        int setsA = Integer.parseInt(partes[2]);
                        int setsB = Integer.parseInt(partes[3]);
                        p.registrarMarcador(setsA, setsB);
                        if (partes.length >= 5) {
                            p.setDetalleSets(partes[4]);
                        }
                        this.llaves.add(p);
                    }
                }
            }
            fileIn.close();
        } catch (FileNotFoundException e) {
            System.out.println("Archivo de llaves no encontrado.");
        } catch (NumberFormatException e) {
            System.out.println("Error de formato en llaves: " + e.getMessage());
        }
    }
}