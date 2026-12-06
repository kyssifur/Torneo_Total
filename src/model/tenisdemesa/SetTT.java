package model.tenisdemesa;

/**
 * Un set de tenis de mesa, con los puntos de cada jugador.
 * Reglas: se gana al llegar a 11 puntos con al menos 2 de diferencia. Si hay 10-10 (o más)
 * se sigue jugando hasta que uno saque 2 de ventaja, así que a partir de 11 el set solo
 * puede terminar con diferencia exacta de 2 (12-10, 13-11, 14-12...).
 */
public final class SetTT {
    public static final int PUNTOS_PARA_GANAR = 11;
    public static final int DIFERENCIA_MINIMA = 2;

    private final int puntosA;
    private final int puntosB;

    public SetTT(int puntosA, int puntosB) {
        String error = validar(puntosA, puntosB);
        if (error != null) throw new IllegalArgumentException(error);
        this.puntosA = puntosA;
        this.puntosB = puntosB;
    }

    /** @return null si el marcador es un set terminado y válido; si no, el motivo. */
    public static String validar(int a, int b) {
        if (a < 0 || b < 0) return "Los puntos no pueden ser negativos.";
        int mayor = Math.max(a, b);
        int menor = Math.min(a, b);
        if (mayor < PUNTOS_PARA_GANAR) {
            return "El set sigue en juego: se gana al llegar a " + PUNTOS_PARA_GANAR + " puntos.";
        }
        if (mayor == PUNTOS_PARA_GANAR) {
            if (mayor - menor < DIFERENCIA_MINIMA) {
                return "Con " + a + "-" + b + " el set sigue en juego: se necesitan "
                    + DIFERENCIA_MINIMA + " puntos de diferencia (12-10, 13-11...).";
            }
            return null;
        }
        if (mayor - menor != DIFERENCIA_MINIMA) {
            return mayor - menor < DIFERENCIA_MINIMA
                ? "Con " + a + "-" + b + " el set sigue en juego: se necesitan "
                    + DIFERENCIA_MINIMA + " puntos de diferencia."
                : "Marcador imposible: pasando de " + PUNTOS_PARA_GANAR + " el set termina con "
                    + DIFERENCIA_MINIMA + " puntos de diferencia (por ejemplo "
                    + (menor + DIFERENCIA_MINIMA) + "-" + menor + ").";
        }
        return null;
    }

    public static boolean esValido(int a, int b) { return validar(a, b) == null; }

    /** Texto "11-7;9-11;11-8" -> lista de sets. Texto vacío = lista vacía. */
    public static java.util.List<SetTT> desdeTexto(String texto) {
        java.util.List<SetTT> sets = new java.util.ArrayList<>();
        if (texto == null || texto.trim().isEmpty()) return sets;
        for (String parte : texto.trim().split(";")) {
            String[] p = parte.trim().split("-");
            if (p.length != 2) throw new IllegalArgumentException("Set con formato inválido: \"" + parte + "\"");
            try {
                sets.add(new SetTT(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim())));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Set con formato inválido: \"" + parte + "\"");
            }
        }
        return sets;
    }

    public static String aTexto(java.util.List<SetTT> sets) {
        StringBuilder sb = new StringBuilder();
        for (SetTT s : sets) {
            if (sb.length() > 0) sb.append(';');
            sb.append(s.puntosA).append('-').append(s.puntosB);
        }
        return sb.toString();
    }

    public int getPuntosA() { return puntosA; }
    public int getPuntosB() { return puntosB; }
    public boolean ganaA() { return puntosA > puntosB; }

    @Override
    public String toString() { return puntosA + "-" + puntosB; }
}
