package ypfb.estructuras;

import java.io.Serializable;

/** Nodo unilateral para ListaSimple (usado por el Arbol N-ario). */
public class Nodo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Object dato;
    private Nodo sig;

    public Nodo() {
        this.dato = null;
        this.sig = null;
    }

    public Nodo(Object dato) {
        this.dato = dato;
        this.sig = null;
    }

    public Object getDato() { return dato; }
    public void setDato(Object dato) { this.dato = dato; }
    public Nodo getSig() { return sig; }
    public void setSig(Nodo sig) { this.sig = sig; }
}
