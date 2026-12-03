package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Evidencia implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, tipo, referencia, descripcion, autor;
    private final LocalDateTime fecha = LocalDateTime.now();

    public Evidencia(String id, String tipo, String referencia, String descripcion, String autor) {
        this.id = id;
        this.tipo = tipo;
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.autor = autor;
    }

    public String getId() { return id; }
    public String getReferencia() { return referencia; }
    public LocalDateTime getFecha() { return fecha; }
    public boolean esValida() { return referencia != null && !referencia.isBlank(); }

    @Override
    public String toString() {
        return id + " [" + tipo + "] ref=" + referencia + " (" + descripcion + ") por " + autor;
    }
}
