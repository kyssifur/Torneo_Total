package controller;

import java.util.ArrayList;

import model.Equipo;
import model.futbol.EquipoFutbol;
import model.futbol.EventoPartido;
import model.futbol.FilaPosicionFutbol;
import model.futbol.JugadorFutbol;
import model.futbol.PartidoFutbol;
import model.futbol.TorneoFutbol;
import persistencia.PersistenciaException;
import persistencia.futbol.RepositorioFutbolArchivo;

/**
 * Controlador del modulo de futbol (MVC).
 * La vista NUNCA toca el modelo para escribir: todo cambio pasa por aqui.
 * Las excepciones del modelo (IllegalArgumentException / IllegalStateException)
 * se dejan subir para que la vista las muestre al usuario.
 * Los datos se guardan en datos/futbol/ (CSV) tras cada cambio y se cargan al crear el controlador.
 */
public class FutbolController {

    private TorneoFutbol torneo;
    private final RepositorioFutbolArchivo repositorio;
    private String errorCarga; // null si los datos se cargaron bien (o no habia nada guardado)

    public FutbolController() {
        // El repositorio empieza con un torneo vacio; si hay datos guardados, cargar() lo reemplaza.
        repositorio = new RepositorioFutbolArchivo(new TorneoFutbol("Torneo de Fútbol"));
        try {
            repositorio.cargar();
        } catch (PersistenciaException ex) {
            errorCarga = ex.getMessage();
        }
        this.torneo = repositorio.getTorneo();
    }

    /** Mensaje si los archivos guardados estaban danados y se arranco vacio; si no, null. */
    public String getErrorCarga() {
        return errorCarga;
    }

    /** Guarda el torneo actual en disco. Se llama tras cada cambio. */
    private void guardar() {
        try {
            repositorio.guardar();
        } catch (PersistenciaException ex) {
            // Se convierte en IllegalStateException para que la vista la muestre como aviso.
            throw new IllegalStateException("El cambio se hizo, pero no se pudo guardar en disco: "
                    + ex.getMessage(), ex);
        }
    }

    // ---------- Torneo ----------

    /** Reemplaza el torneo actual por uno nuevo y vacio. */
    public void nuevoTorneo(String nombre) {
        this.torneo = new TorneoFutbol(nombre.trim()); // si el nombre es invalido lanza antes de reemplazar
        repositorio.setTorneo(this.torneo);
        guardar();
    }

    public String getNombreTorneo() {
        return torneo.getNombre();
    }

    // ---------- Equipos y jugadores ----------

    public void registrarEquipo(String nombre, int ranking, int nivelFuerza) {
        torneo.registrarEquipoExistente(new EquipoFutbol(nombre.trim(), ranking, nivelFuerza));
        guardar();
    }

    public ArrayList<EquipoFutbol> getEquipos() {
        ArrayList<EquipoFutbol> lista = new ArrayList<>();
        for (Equipo e : torneo.getEquipos()) {
            if (e instanceof EquipoFutbol) {
                lista.add((EquipoFutbol) e);
            }
        }
        return lista;
    }

    public void agregarJugador(EquipoFutbol equipo, String nombre, String id, String posicion, int camiseta, boolean titular) {
        if (equipo == null) {
            throw new IllegalArgumentException("Primero selecciona un equipo");
        }
        equipo.addJugador(new JugadorFutbol(nombre.trim(), id.trim(), posicion, camiseta, titular));
        guardar();
    }

    // ---------- Fixture, resultados y eventos ----------

    public boolean fixtureGenerado() {
        return !torneo.getPartidos().isEmpty();
    }

    public void generarFixture() {
        torneo.crearLlaves();
        guardar();
    }

    public ArrayList<PartidoFutbol> getPartidos() {
        return torneo.getPartidos();
    }

    public void registrarResultado(int indicePartido, int golesA, int golesB) {
        torneo.registrarResultado(indicePartido, golesA, golesB);
        guardar();
    }

    public void agregarEvento(int indicePartido, EventoPartido.Tipo tipo, JugadorFutbol jugador, int minuto) {
        if (indicePartido < 0 || indicePartido >= torneo.getPartidos().size()) {
            throw new IllegalArgumentException("Selecciona un partido");
        }
        torneo.getPartidos().get(indicePartido).agregarEvento(new EventoPartido(tipo, jugador, minuto));
        guardar();
    }

    // ---------- Tabla ----------

    public ArrayList<FilaPosicionFutbol> getTabla() {
        return torneo.calcularTabla();
    }

    // ---------- Utilidad para probar la GUI ----------

    //Genera equipos y roles para ejemplo automático
    public void cargarDatosEjemplo() {
        String[] nombres = {"Nankatsu SC", "Secundaria Raimon", "Blue Lock Eleven", "Esperion Tokyo City"};
        String[] posiciones = {"Portero", "Defensa", "Mediocampista", "Delantero"};
        int[] camisetas = {1, 4, 8, 9};
        for (int t = 0; t < nombres.length; t++) {
            EquipoFutbol equipo = new EquipoFutbol(nombres[t], t + 1, 80 - t * 5);
            for (int i = 0; i < posiciones.length; i++) {
                equipo.addJugador(new JugadorFutbol(
                        posiciones[i] + " " + nombres[t], "F" + (t * 10 + i + 1),
                        posiciones[i], camisetas[i], true));
            }
            torneo.registrarEquipoExistente(equipo);
        }
        guardar();
    }
}