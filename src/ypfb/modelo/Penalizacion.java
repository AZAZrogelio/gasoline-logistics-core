package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Penalizacion implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final Incidencia incidencia;
    private final Castigo castigoAsignado; // vertice hallado en ArbolCastigos
    private final String jefeInmediatoId;  // hallado en ArbolEmpleados
    private String jefeEscaladoId = "";    // si es demasiado grave
    private String responsable = "", observacion = "";
    private EstadoPenalizacion estado = EstadoPenalizacion.PROPUESTA;
    private final int puntos;
    private boolean puntosDescontados = false;
    private final LocalDateTime fecha = LocalDateTime.now();

    public Penalizacion(String id, Incidencia incidencia, Castigo castigoAsignado, String jefeInmediatoId) {
        this.id = id;
        this.incidencia = incidencia;
        this.castigoAsignado = castigoAsignado;
        this.jefeInmediatoId = jefeInmediatoId;
        this.puntos = castigoAsignado != null ? castigoAsignado.getPuntosDescuento() : 0;
    }

    public String getId() { return id; }
    public Incidencia getIncidencia() { return incidencia; }
    public Castigo getCastigoAsignado() { return castigoAsignado; }
    public String getJefeInmediatoId() { return jefeInmediatoId; }
    public String getJefeEscaladoId() { return jefeEscaladoId == null ? "" : jefeEscaladoId; }
    public void setJefeEscaladoId(String id) { this.jefeEscaladoId = (id == null ? "" : id); }
    public EstadoPenalizacion getEstado() { return estado; }
    public int getPuntos() { return puntos; }
    public String getResponsable() { return responsable == null ? "" : responsable; }
    public String getObservacion() { return observacion == null ? "" : observacion; }
    public boolean isPuntosDescontados() { return puntosDescontados; }
    public void setPuntosDescontados(boolean v) { this.puntosDescontados = v; }
    public LocalDateTime getFecha() { return fecha; }

    public void aprobar(String u, String d) {
        if (estado != EstadoPenalizacion.PROPUESTA && estado != EstadoPenalizacion.SUSPENDIDA) {
            throw new IllegalStateException("La propuesta ya fue procesada");
        }
        estado = EstadoPenalizacion.APROBADA;
        responsable = (u == null ? "" : u);
        observacion = (d == null ? "" : d);
    }

    public void rechazar(String u, String d) {
        if (estado != EstadoPenalizacion.PROPUESTA) {
            throw new IllegalStateException("La propuesta ya fue procesada");
        }
        estado = EstadoPenalizacion.RECHAZADA;
        responsable = (u == null ? "" : u);
        observacion = (d == null ? "" : d);
    }

    public void apelar() {
        if (estado != EstadoPenalizacion.APROBADA) {
            throw new IllegalStateException("Solo se apela una penalizacion aprobada");
        }
        estado = EstadoPenalizacion.APELADA;
    }

    public void suspender(String u, String d) {
        if (estado == EstadoPenalizacion.ANULADA || estado == EstadoPenalizacion.CERRADA) {
            throw new IllegalStateException("Tramite cerrado");
        }
        estado = EstadoPenalizacion.SUSPENDIDA;
        responsable = (u == null ? "" : u);
        observacion = (d == null ? "" : d);
    }

    /** Libera/anula el castigo por justificacion, apelacion aceptada o merito. */
    public void anular(String u, String d) {
        if (estado == EstadoPenalizacion.ANULADA || estado == EstadoPenalizacion.CERRADA || estado == EstadoPenalizacion.RECHAZADA) {
            throw new IllegalStateException("La penalizacion no puede ser anulada en estado " + estado);
        }
        estado = EstadoPenalizacion.ANULADA;
        responsable = (u == null ? "" : u);
        observacion = (d == null ? "" : d);
    }

    public void cerrar(String u) {
        estado = EstadoPenalizacion.CERRADA;
        responsable = (u == null ? "" : u);
    }

    @Override
    public String toString() {
        String castigoTxt = castigoAsignado != null ? castigoAsignado.getNombre() : "Sin castigo";
        String escalaTxt = jefeEscaladoId.isBlank() ? "" : " | EscaladoA=" + jefeEscaladoId;
        return id + " | Cond=" + incidencia.getConductorId() + " | Castigo=" + castigoTxt
                + " | Estado=" + estado + " | JefeInm=" + jefeInmediatoId + escalaTxt
                + " | -" + puntos + " pts" + (observacion.isBlank() ? "" : " | Obs: " + observacion);
    }
}
