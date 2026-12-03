package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Incidencia implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, conductorId, viajeId, descripcion;
    private String justificacion = "", estado = "PENDIENTE";
    private Evidencia evidenciaRespaldo;
    private final TipoIncidencia tipo;
    private final Gravedad gravedad;
    private final LocalDateTime fecha = LocalDateTime.now();

    public Incidencia(String id, String conductorId, String viajeId,
                      TipoIncidencia tipo, Gravedad gravedad, String descripcion) {
        this.id = id;
        this.conductorId = conductorId;
        this.viajeId = viajeId;
        this.tipo = tipo;
        this.gravedad = gravedad;
        this.descripcion = descripcion;
    }

    public String getId() { return id; }
    public String getConductorId() { return conductorId; }
    public String getViajeId() { return viajeId; }
    public String getDescripcion() { return descripcion; }
    public TipoIncidencia getTipo() { return tipo; }
    public Gravedad getGravedad() { return gravedad; }
    public String getEstado() { return estado; }
    public String getJustificacion() { return justificacion; }
    public Evidencia getEvidenciaRespaldo() { return evidenciaRespaldo; }
    public LocalDateTime getFecha() { return fecha; }

    /** Registra una justificacion valida y cambia el estado de la incidencia a OBSERVADA/JUSTIFICADA. */
    public void justificar(String texto) {
        this.justificacion = texto == null ? "" : texto;
        if (!this.justificacion.isBlank()) {
            this.estado = "OBSERVADA";
        }
    }

    public void adjuntarEvidenciaJustificacion(String texto, Evidencia ev) {
        justificar(texto);
        this.evidenciaRespaldo = ev;
        if (ev != null && ev.esValida()) {
            this.estado = "JUSTIFICADA";
        }
    }

    public void cambiarEstado(String nuevoEstado) { this.estado = nuevoEstado; }

    public boolean requiereEscalamiento() {
        return gravedad == Gravedad.GRAVE || gravedad == Gravedad.CRITICA;
    }

    @Override
    public String toString() {
        return id + " | Cond=" + conductorId + " | " + tipo + " | " + gravedad
                + " | Est=" + estado + " | " + descripcion
                + (justificacion.isBlank() ? "" : " | Justif: " + justificacion);
    }
}
