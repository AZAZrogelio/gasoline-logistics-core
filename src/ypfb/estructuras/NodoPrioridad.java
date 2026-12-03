package ypfb.estructuras;

import java.io.Serializable;

/**
 * Nodo enlazado propio para ColaPrioridad (menor clave numerica = mayor prioridad/urgencia).
 */
public class NodoPrioridad implements Serializable {
    private static final long serialVersionUID = 1L;

    private Object dato;
    private double prioridad;
    private NodoPrioridad sig;

    public NodoPrioridad(Object dato, double prioridad) {
        this.dato = dato;
        this.prioridad = prioridad;
        this.sig = null;
    }

    public Object getDato() { return dato; }
    public void setDato(Object dato) { this.dato = dato; }
    public double getPrioridad() { return prioridad; }
    public void setPrioridad(double prioridad) { this.prioridad = prioridad; }
    public NodoPrioridad getSig() { return sig; }
    public void setSig(NodoPrioridad sig) { this.sig = sig; }
}
