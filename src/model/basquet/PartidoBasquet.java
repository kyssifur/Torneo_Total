package model.basquet;

import model.Equipo;
import java.io.Serializable;

public class PartidoBasquet implements Serializable {
    private static final long serialVersionUID = 1L;

    private Equipo equipoA;
    private Equipo equipoB;
    private int puntosA;
    private int puntosB;
    private boolean finalizado;

    public PartidoBasquet(Equipo equipoA, Equipo equipoB) {
        this.equipoA = equipoA;
        this.equipoB = equipoB;
    }

    /** Marcador en vivo: no define ganador hasta llamar a finalizar(). */
    public void registrarMarcador(int puntosA, int puntosB) {
        if (finalizado) throw new IllegalStateException("El partido ya finalizó");
        if (puntosA < 0 || puntosB < 0) throw new IllegalArgumentException("Los puntos no pueden ser negativos");
        this.puntosA = puntosA;
        this.puntosB = puntosB;
    }

    public void finalizar() {
        if (puntosA == puntosB) throw new IllegalStateException("No se puede finalizar un partido empatado");
        finalizado = true;
    }

    /** Para reconstruir un partido guardado. */
    public void restaurar(int puntosA, int puntosB, boolean finalizado) {
        this.puntosA = puntosA;
        this.puntosB = puntosB;
        this.finalizado = finalizado && puntosA != puntosB;
    }

    public boolean isFinalizado() { return finalizado; }

    public Equipo getGanador() {
        if (!finalizado) return null;
        return puntosA > puntosB ? equipoA : equipoB;
    }

    public String getResumen() {
        String nombreGanador = finalizado ? getGanador().getNombre() : "Empate / En juego";
        return equipoA.getNombre() + " (" + puntosA + ") vs " + equipoB.getNombre() + " (" + puntosB + ") \nGanador: " + nombreGanador;
    }

    public Equipo getEquipoA() { return equipoA; }
    public Equipo getEquipoB() { return equipoB; }
    public int getPuntosA() { return puntosA; }
    public int getPuntosB() { return puntosB; }
}