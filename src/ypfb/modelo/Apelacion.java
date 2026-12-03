package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Apelacion implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, penalizacionId, conductorId, motivo, evidencia;
    private String estado = "PENDIENTE", revisor = "", respuesta = "";
    private final LocalDateTime fecha = LocalDateTime.now();

    public Apelacion(String id, String p, String c, String m, String e) {
        this.id = id;
        this.penalizacionId = p;
        this.conductorId = c;
        this.motivo = m;
        this.evidencia = e;
    }

    public String getId() { return id; }
    public String getPenalizacionId() { return penalizacionId; }
    public String getConductorId() { return conductorId; }
    public String getMotivo() { return motivo; }
    public String getEvidencia() { return evidencia; }
    public String getEstado() { return estado; }
    public String getRevisor() { return revisor; }
    public String getRespuesta() { return respuesta; }
    public LocalDateTime getFecha() { return fecha; }

    public void aceptar(String u, String r) { resolver("ACEPTADA", u, r); }
    public void rechazar(String u, String r) { resolver("RECHAZADA", u, r); }

    private void resolver(String e, String u, String r) {
        if (!estado.equals("PENDIENTE")) throw new IllegalStateException("Apelacion ya resuelta");
        estado = e;
        revisor = u;
        respuesta = r;
    }

    @Override
    public String toString() {
        return id + " | Pen=" + penalizacionId + " | Cond=" + conductorId
                + " | " + estado + " | Motivo=" + motivo + " | Evid=" + evidencia;
    }
}
