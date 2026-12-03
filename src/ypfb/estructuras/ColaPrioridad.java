package ypfb.estructuras;

import java.io.Serializable;

/**
 * Cola de prioridad propia (min-priority queue) implementada con enlaces propios.
 * Usada en:
 *  1) Algoritmo de Dijkstra con cola de prioridad (Objetivo 2).
 *  2) Priorizacion de despachos urgentes a estaciones con bajo stock (Seccion 1.7.4).
 */
public class ColaPrioridad implements Serializable {
    private static final long serialVersionUID = 1L;

    private NodoPrioridad frente;
    private int n;

    public ColaPrioridad() {
        this.frente = null;
        this.n = 0;
    }

    public boolean esVacia() { return frente == null; }
    public int nroElem() { return n; }
    public NodoPrioridad getFrenteNodo() { return frente; }

    /** Inserta manteniendo orden ascendente de clave (menor valor sale primero). */
    public void insertar(Object dato, double prioridad) {
        NodoPrioridad nuevo = new NodoPrioridad(dato, prioridad);
        if (frente == null || prioridad < frente.getPrioridad()) {
            nuevo.setSig(frente);
            frente = nuevo;
        } else {
            NodoPrioridad q = frente;
            while (q.getSig() != null && q.getSig().getPrioridad() <= prioridad) {
                q = q.getSig();
            }
            nuevo.setSig(q.getSig());
            q.setSig(nuevo);
        }
        n++;
    }

    /** Extrae y retorna el elemento mas urgente / de menor clave. */
    public Object extraerMinimo() {
        if (esVacia()) return null;
        Object d = frente.getDato();
        frente = frente.getSig();
        n--;
        return d;
    }

    public Object verMinimo() {
        return esVacia() ? null : frente.getDato();
    }

    public double verPrioridadMinima() {
        return esVacia() ? Double.MAX_VALUE : frente.getPrioridad();
    }

    public void vaciar() {
        frente = null;
        n = 0;
    }

    public ListaDoble obtenerElementosEnOrden() {
        ListaDoble copia = new ListaDoble();
        NodoPrioridad q = frente;
        while (q != null) {
            copia.adiFin(q.getDato());
            q = q.getSig();
        }
        return copia;
    }

    public void mostrar() {
        if (esVacia()) {
            System.out.println("   (cola de prioridad vacia)");
            return;
        }
        int pos = 1;
        NodoPrioridad q = frente;
        while (q != null) {
            System.out.println(String.format("   #%d [clave=%.2f] %s", pos++, q.getPrioridad(), q.getDato()));
            q = q.getSig();
        }
    }
}
