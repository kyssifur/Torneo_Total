package model.futbol;

/**
 * Evento ocurrido durante un partido de futbol (gol, autogol, tarjeta).
 */
public class EventoPartido {

    /**
     * Tipos de evento. Los CSV guardan name() (por ejemplo TARJETA_AMARILLA),
     * asi que toString() puede mostrar una etiqueta legible sin afectar los archivos.
     */
    public enum Tipo {
        GOL("Gol"),
        AUTOGOL("Autogol"),
        TARJETA_AMARILLA("Tarjeta amarilla"),
        TARJETA_ROJA("Tarjeta roja");

        private final String etiqueta;

        Tipo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final Tipo tipo;
    private final JugadorFutbol jugador;
    private final int minuto;

    public EventoPartido(Tipo tipo, JugadorFutbol jugador, int minuto) {
        if (tipo == null || jugador == null) {
            throw new IllegalArgumentException("El evento necesita tipo y jugador");
        }
        if (minuto < 0 || minuto > 130) {
            throw new IllegalArgumentException("Minuto invalido: " + minuto);
        }
        this.tipo = tipo;
        this.jugador = jugador;
        this.minuto = minuto;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public JugadorFutbol getJugador() {
        return jugador;
    }

    public int getMinuto() {
        return minuto;
    }

    @Override
    public String toString() {
        return minuto + "' " + tipo + " - " + jugador.getNombre();
    }
}