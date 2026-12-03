package ypfb.estructuras;

import java.io.Serializable;

/** Vertice de Arbol N-ario unilateral (el hijo no apunta al padre). */
public class VerticeN implements Serializable {
    private static final long serialVersionUID = 1L;
    private Object dato;
    private ListaSimple hijos;

    public VerticeN() {
        this.dato = null;
        this.hijos = new ListaSimple();
    }

    public VerticeN(Object dato) {
        this.dato = dato;
        this.hijos = new ListaSimple();
    }

    public Object getDato() { return dato; }
    public void setDato(Object dato) { this.dato = dato; }
    public ListaSimple getHijos() { return hijos; }
    public int grado() { return hijos.nroElem(); }
    public boolean esHoja() { return hijos.esVacia(); }
}
