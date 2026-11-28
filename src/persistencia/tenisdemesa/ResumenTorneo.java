package persistencia.tenisdemesa;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/** Datos de un torneo guardado que bastan para listarlo y buscarlo sin cargarlo completo. */
public final class ResumenTorneo {
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final int id;
    private final String deporte;
    private final String nombre;
    private final Date fechaInicio;
    private final String fase;

    ResumenTorneo(int id, String deporte, String nombre, Date fechaInicio, String fase) {
        this.id = id;
        this.deporte = deporte;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fase = fase;
    }

    public int getId() { return id; }
    public String getDeporte() { return deporte; }
    public String getNombre() { return nombre; }
    public String getFase() { return fase; }

    public LocalDate getFecha() {
        return fechaInicio.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public String getFechaTexto() { return getFecha().format(FORMATO_FECHA); }
}
