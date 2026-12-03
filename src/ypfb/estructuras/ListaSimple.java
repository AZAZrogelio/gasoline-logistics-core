package ypfb.estructuras;

import java.io.Serializable;

/** Lista enlazada simple unilateral (el hijo no apunta al padre). */
public class ListaSimple implements Serializable {
    private static final long serialVersionUID = 1L;
    private Nodo p;
    private int n;

    public ListaSimple() {
        p = null;
        n = 0;
    }

    public Nodo getP() { return p; }
    public boolean esVacia() { return p == null; }
    public int nroElem() { return n; }

    public void adicionar(Object elem) {
        Nodo nuevo = new Nodo(elem);
        if (esVacia()) {
            p = nuevo;
        } else {
            Nodo q = p;
            while (q.getSig() != null) {
                q = q.getSig();
            }
            q.setSig(nuevo);
        }
        n++;
    }

    public boolean eliminar(Object elem) {
        Nodo ant = null;
        Nodo q = p;
        while (q != null && !sonIguales(q.getDato(), elem)) {
            ant = q;
            q = q.getSig();
        }
        if (q == null) return false;
        if (ant == null) {
            p = q.getSig();
        } else {
            ant.setSig(q.getSig());
        }
        n--;
        return true;
    }

    private boolean sonIguales(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    public void mostrar() {
        Nodo q = p;
        while (q != null) {
            System.out.println(q.getDato());
            q = q.getSig();
        }
    }
}
