package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Merito implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, conductorId, descripcion;
    private final int puntos;
    private final LocalDateTime fecha = LocalDateTime.now();

    public Merito(String id, String c, String d, int p) {
        this.id = id;
        this.conductorId = c;
        this.descripcion = d;
        this.puntos = p;
    }

    public String getId() { return id; }
    public String getConductorId() { return conductorId; }
    public String getDescripcion() { return descripcion; }
    public int getPuntos() { return puntos; }
    public LocalDateTime getFecha() { return fecha; }

    @Override
    public String toString() {
        return id + " | Cond=" + conductorId + " | " + descripcion + " | +" + puntos + " pts";
    }
}
