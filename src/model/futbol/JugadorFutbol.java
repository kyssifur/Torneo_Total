package model.futbol;

import model.Jugador;

/**
 * Jugador de futbol: hereda de Jugador y agrega estadisticas propias del deporte.
 */
public class JugadorFutbol extends Jugador {

    private int goles;
    private int autogoles;
    private int tarjetasAmarillas;
    private int tarjetasRojas;
    private boolean titular;

    // Mismo orden de parametros que Jugador: nombre, id, posicion, camiseta
    public JugadorFutbol(String nombre, String id, String posicion, int numeroCamiseta, boolean titular) {
        super(nombre, id, posicion, numeroCamiseta);
        this.titular = titular;
    }

    public void registrarGol() {
        goles++;
    }

    public void registrarAutogol() {
        autogoles++;
    }

    public void registrarTarjetaAmarilla() {
        tarjetasAmarillas++;
    }

    public void registrarTarjetaRoja() {
        tarjetasRojas++;
    }

    // Se usan al eliminar un evento de un partido (nunca bajan de cero).
    public void quitarGol() {
        if (goles > 0) {
            goles--;
        }
    }

    public void quitarAutogol() {
        if (autogoles > 0) {
            autogoles--;
        }
    }

    public void quitarTarjetaAmarilla() {
        if (tarjetasAmarillas > 0) {
            tarjetasAmarillas--;
        }
    }

    public void quitarTarjetaRoja() {
        if (tarjetasRojas > 0) {
            tarjetasRojas--;
        }
    }

    public int getGoles() {
        return goles;
    }

    public int getAutogoles() {
        return autogoles;
    }

    public int getTarjetasAmarillas() {
        return tarjetasAmarillas;
    }

    public int getTarjetasRojas() {
        return tarjetasRojas;
    }

    public boolean isTitular() {
        return titular;
    }

    public void setTitular(boolean titular) {
        this.titular = titular;
    }

    @Override
    public String toString() {
        return super.toString() + " [goles=" + goles + (autogoles > 0 ? ", autogoles=" + autogoles : "")
                + ", amarillas=" + tarjetasAmarillas
                + ", rojas=" + tarjetasRojas + (titular ? ", titular" : "") + "]";
    }
}