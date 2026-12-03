package ypfb.estructuras;

import java.io.Serializable;

/** Nodo bilateral para ListaDoble (usado por Grafo, Pila, Cola y registros). */
public class NodoD implements Serializable {
    private static final long serialVersionUID = 1L;
    private Object dato;
    private NodoD ant;
    private NodoD sig;

    public NodoD() {
        this.dato = null;
        this.ant = null;
        this.sig = null;
    }

    public NodoD(Object dato) {
        this.dato = dato;
        this.ant = null;
        this.sig = null;
    }

    public Object getDato() { return dato; }
    public void setDato(Object dato) { this.dato = dato; }
    public NodoD getAnt() { return ant; }
    public void setAnt(NodoD ant) { this.ant = ant; }
    public NodoD getSig() { return sig; }
    public void setSig(NodoD sig) { this.sig = sig; }

    @Override
    public String toString() { return String.valueOf(dato); }
}
