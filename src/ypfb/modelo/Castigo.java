package ypfb.modelo;

import java.io.Serializable;

/** Clase Castigo: representa la sancion tipificada dentro del ArbolCastigos. */
public class Castigo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Gravedad gravedad;
    private int severidad;        // 1=Leve, 2=Moderada, 3=Grave, 4=Critica
    private int puntosDescuento;
    private boolean requiereGerencia; // true si es demasiado grave

    public Castigo(String codigo, String nombre, Gravedad gravedad, int severidad,
                   int puntosDescuento, String descripcion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.gravedad = gravedad;
        this.severidad = severidad;
        this.puntosDescuento = Math.max(0, puntosDescuento);
        this.descripcion = descripcion;
        this.requiereGerencia = (gravedad == Gravedad.GRAVE || gravedad == Gravedad.CRITICA || severidad >= 3);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public Gravedad getGravedad() { return gravedad; }
    public int getSeveridad() { return severidad; }
    public int getPuntosDescuento() { return puntosDescuento; }
    public boolean isRequiereGerencia() { return requiereGerencia; }

    /** Indica si el castigo es demasiado grave y debe escalar al jefe superior (Gerencia). */
    public boolean esDemasiadoGrave() {
        return requiereGerencia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (o instanceof String) {
            String s = (String) o;
            return (codigo != null && codigo.equalsIgnoreCase(s))
                    || (nombre != null && nombre.equalsIgnoreCase(s));
        }
        if (!(o instanceof Castigo)) return false;
        Castigo otro = (Castigo) o;
        return codigo != null && otro.codigo != null && codigo.equalsIgnoreCase(otro.codigo);
    }

    @Override
    public int hashCode() {
        return codigo == null ? 0 : codigo.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nombre + " (Gravedad=" + gravedad
                + ", Sev=" + severidad + ", -" + puntosDescuento + " pts"
                + (requiereGerencia ? ", ESCALA A GERENCIA" : ", Jefe Inmediato") + ")";
    }
}
