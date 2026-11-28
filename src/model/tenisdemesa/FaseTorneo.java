package model.tenisdemesa;

public enum FaseTorneo {
    REGISTRO("Registro de jugadores"),
    GRUPOS("Fase de grupos"),
    ELIMINATORIAS("Eliminación directa"),
    FINALIZADO("Torneo finalizado");

    private final String etiqueta;

    FaseTorneo(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }

    public static FaseTorneo de(TorneoTenisDeMesa torneo) {
        if (torneo.getCampeon() != null) return FINALIZADO;
        if (torneo.hayLlaves()) return ELIMINATORIAS;
        if (!torneo.getGrupos().isEmpty()) return GRUPOS;
        return REGISTRO;
    }
}
