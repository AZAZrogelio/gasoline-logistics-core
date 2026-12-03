package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro de operacion almacenable en la Pila de Historial (LIFO) con datos para revertir/deshacer.
 */
public class OperacionHistorial implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TIPO_LLENAR_CISTERNA = "LLENAR_CISTERNA";
    public static final String TIPO_VACIAR_CISTERNA = "VACIAR_CISTERNA";
    public static final String TIPO_ENCOLAR_TURNO = "ENCOLAR_TURNO";
    public static final String TIPO_ATENDER_TURNO = "ATENDER_TURNO";
    public static final String TIPO_ENCOLAR_CISTERNA = "ENCOLAR_CISTERNA";
    public static final String TIPO_ATENDER_CISTERNA = "ATENDER_CISTERNA";
    public static final String TIPO_CAMBIO_CARRETERA = "CAMBIO_CARRETERA";
    public static final String TIPO_DESPACHO_URGENTE = "DESPACHO_URGENTE";

    private final String idOperacion;
    private final String tipo;
    private final String descripcion;
    private final String ref1;
    private final String ref2;
    private final double cantidad;
    private final boolean banderaPrevia;
    private final Object objetoRespaldo;
    private final String fechaHora;

    public OperacionHistorial(String idOperacion, String tipo, String descripcion,
                              String ref1, String ref2, double cantidad,
                              boolean banderaPrevia, Object objetoRespaldo) {
        this.idOperacion = idOperacion;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.ref1 = ref1;
        this.ref2 = ref2;
        this.cantidad = cantidad;
        this.banderaPrevia = banderaPrevia;
        this.objetoRespaldo = objetoRespaldo;
        this.fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String getIdOperacion() { return idOperacion; }
    public String getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public String getRef1() { return ref1; }
    public String getRef2() { return ref2; }
    public double getCantidad() { return cantidad; }
    public boolean isBanderaPrevia() { return banderaPrevia; }
    public Object getObjetoRespaldo() { return objetoRespaldo; }
    public String getFechaHora() { return fechaHora; }

    @Override
    public String toString() {
        return idOperacion + " [" + fechaHora + "] " + tipo + " — " + descripcion;
    }
}
