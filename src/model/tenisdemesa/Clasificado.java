package model.tenisdemesa;

public final class Clasificado {
    private final JugadorTT jugador;
    private final int indiceGrupo;
    private final int posicion;

    public Clasificado(JugadorTT jugador, int indiceGrupo, int posicion) {
        this.jugador = jugador;
        this.indiceGrupo = indiceGrupo;
        this.posicion = posicion;
    }

    public JugadorTT getJugador() { return jugador; }
    public int getIndiceGrupo() { return indiceGrupo; }
    public int getPosicion() { return posicion; }
    public boolean esPrimero() { return posicion == 1; }

    public String getEtiqueta() {
        return posicion + "º " + (char) ('A' + indiceGrupo);
    }
}
