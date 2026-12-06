package model.tenisdemesa;

/**
 * Jugador de Tenis de Mesa.
 * UML: nombre, id, ranking, nivelFuerza.
 */
public class JugadorTT {
    public static final int NIVEL_MIN = 1;
    public static final int NIVEL_MAX = 10;   // se muestra como 5 estrellas: 1 estrella = 2 puntos

    private String nombre;
    private String id;
    private int ranking;      // puntos acumulados de ranking
    private int nivelFuerza;  // 1 (bajo) a 10 (alto)

    public JugadorTT(String nombre, String id, int nivelFuerza) {
        validarNivel(nivelFuerza);
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del jugador no puede estar vacío.");
        }
        this.nombre = nombre;
        this.id = id;
        this.nivelFuerza = nivelFuerza;
        this.ranking = 0;
    }

    private static void validarNivel(int nivel) {
        if (nivel < NIVEL_MIN || nivel > NIVEL_MAX) {
            throw new IllegalArgumentException(
                "El nivel de fuerza debe estar entre " + NIVEL_MIN + " y " + NIVEL_MAX + ".");
        }
    }

    public void sumarPuntos(int puntos) { this.ranking += puntos; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getRanking() { return ranking; }
    public void setRanking(int ranking) { this.ranking = ranking; }
    public int getNivelFuerza() { return nivelFuerza; }
    public void setNivelFuerza(int nivelFuerza) {
        validarNivel(nivelFuerza);
        this.nivelFuerza = nivelFuerza;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JugadorTT && ((JugadorTT) o).id.equals(this.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return nombre + " [" + id + "] (fuerza " + nivelFuerza + ", ranking " + ranking + " pts)";
    }
}
