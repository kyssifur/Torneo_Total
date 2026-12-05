package persistencia.tenisdemesa;

import java.text.Normalizer;
import java.util.Locale;

public enum CriterioBusqueda {
    NOMBRE("Nombre"),
    ID("ID"),
    DEPORTE("Deporte"),
    FECHA("Fecha (dd/mm/aaaa)");

    private final String etiqueta;

    CriterioBusqueda(String etiqueta) { this.etiqueta = etiqueta; }

    /** Un texto vacío coincide con todos. La fecha admite fragmentos, por ejemplo "11/2026". */
    public boolean coincide(ResumenTorneo torneo, String texto) {
        String buscado = normalizar(texto);
        if (buscado.isEmpty()) return true;
        switch (this) {
            case ID: return String.valueOf(torneo.getId()).equals(buscado);
            case DEPORTE: return normalizar(torneo.getDeporte()).contains(buscado);
            case FECHA: return torneo.getFechaTexto().contains(buscado);
            default: return normalizar(torneo.getNombre()).contains(buscado);
        }
    }

    /** Ignora mayúsculas, tildes y espacios sobrantes. */
    private static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() { return etiqueta; }
}
