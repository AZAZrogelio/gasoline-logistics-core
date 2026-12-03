package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistroAuditoria implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String usuario, accion, detalle;
    private final String fecha;

    public RegistroAuditoria(String u, String a, String d) {
        this.usuario = u;
        this.accion = a;
        this.detalle = d;
        this.fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getUsuario() { return usuario; }
    public String getAccion() { return accion; }
    public String getDetalle() { return detalle; }
    public String getFecha() { return fecha; }

    @Override
    public String toString() {
        return fecha + " | " + usuario + " | " + accion + " | " + detalle;
    }
}
