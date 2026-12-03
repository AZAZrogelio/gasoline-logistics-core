package ypfb.modelo;

import java.io.Serializable;

/** Clase base de empleado/usuario en la jerarquia institucional. */
public class UsuarioSistema implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, nombre, telefono, correo;
    private Rol rol;
    private boolean activo = true;

    public UsuarioSistema(String id, String nombre, String telefono, String correo, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.rol = rol;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String resumen() { return id + " - " + nombre + " (" + rol + ")"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (id == null || o == null) return false;
        if (o instanceof String) return id.equalsIgnoreCase((String) o);
        if (!(o instanceof UsuarioSistema)) return false;
        UsuarioSistema otro = (UsuarioSistema) o;
        return otro.id != null && id.equalsIgnoreCase(otro.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.toUpperCase().hashCode();
    }

    @Override
    public String toString() { return resumen(); }
}
