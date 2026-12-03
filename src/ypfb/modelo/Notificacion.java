package ypfb.modelo;

import java.io.Serializable;

public class Notificacion implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id, destinatario, titulo, mensaje, categoria;
    private boolean leida;

    public Notificacion(String id, String d, String t, String m, String c) {
        this.id = id;
        this.destinatario = d;
        this.titulo = t;
        this.mensaje = m;
        this.categoria = c;
    }

    public String getId() { return id; }
    public String getDestinatario() { return destinatario; }
    public String getTitulo() { return titulo; }
    public String getMensaje() { return mensaje; }
    public String getCategoria() { return categoria; }
    public boolean isLeida() { return leida; }

    public void marcarLeida() { leida = true; }

    @Override
    public String toString() {
        return "[" + (leida ? "LEIDA" : "NUEVA") + "] (" + categoria + ") "
                + titulo + " -> " + destinatario + ": " + mensaje;
    }
}
