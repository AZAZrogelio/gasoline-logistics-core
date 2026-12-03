package ypfb.estructuras;

import java.io.Serializable;

/** Lista doblemente enlazada unificada (reemplaza ListaDoble + LDoble + LDNormal). */
public class ListaDoble implements Serializable {
    private static final long serialVersionUID = 1L;
    private NodoD p; // primero (cabecera)
    private NodoD u; // ultimo (fin)
    private int n;

    public ListaDoble() {
        p = null;
        u = null;
        n = 0;
    }

    public NodoD getP() { return p; }
    public NodoD getCabecera() { return p; }
    public NodoD getFin() { return u; }
    public boolean esVacia() { return p == null; }
    public int nroElem() { return n; }

    public void adiPrimero(Object elem) {
        NodoD nuevo = new NodoD(elem);
        if (esVacia()) {
            p = u = nuevo;
        } else {
            nuevo.setSig(p);
            p.setAnt(nuevo);
            p = nuevo;
        }
        n++;
    }

    public void adiFin(Object elem) {
        NodoD nuevo = new NodoD(elem);
        if (esVacia()) {
            p = u = nuevo;
        } else {
            nuevo.setAnt(u);
            u.setSig(nuevo);
            u = nuevo;
        }
        n++;
    }

    public void adicionar(Object elem) {
        adiFin(elem);
    }

    public Object eliPrimero() {
        if (esVacia()) return null;
        Object d = p.getDato();
        if (p == u) {
            p = u = null;
        } else {
            p = p.getSig();
            p.setAnt(null);
        }
        n--;
        return d;
    }

    public Object eliFin() {
        if (esVacia()) return null;
        Object d = u.getDato();
        if (p == u) {
            p = u = null;
        } else {
            u = u.getAnt();
            u.setSig(null);
        }
        n--;
        return d;
    }

    public boolean eliminar(Object elem) {
        NodoD q = p;
        while (q != null && !sonIguales(q.getDato(), elem)) {
            q = q.getSig();
        }
        if (q == null) return false;
        if (q.getAnt() == null) {
            p = q.getSig();
        } else {
            q.getAnt().setSig(q.getSig());
        }
        if (q.getSig() == null) {
            u = q.getAnt();
        } else {
            q.getSig().setAnt(q.getAnt());
        }
        n--;
        return true;
    }

    private boolean sonIguales(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    public Object eliminarEnPosicion(int pos1Based) {
        if (pos1Based < 1 || pos1Based > n) return null;
        if (pos1Based == 1) return eliPrimero();
        if (pos1Based == n) return eliFin();
        NodoD q = p;
        for (int i = 1; i < pos1Based; i++) q = q.getSig();
        Object d = q.getDato();
        q.getAnt().setSig(q.getSig());
        q.getSig().setAnt(q.getAnt());
        n--;
        return d;
    }

    // Devuelve el elemento en indice 0..n-1
    public Object get(int i) {
        if (i < 0 || i >= n) return null;
        NodoD q = p;
        int k = 0;
        while (q != null && k < i) {
            q = q.getSig();
            k++;
        }
        return q == null ? null : q.getDato();
    }

    public Object primero() { return esVacia() ? null : p.getDato(); }
    public Object ultimo() { return esVacia() ? null : u.getDato(); }

    public void vaciar() {
        p = u = null;
        n = 0;
    }

    public void mostrar() {
        for (NodoD q = p; q != null; q = q.getSig()) {
            System.out.println("   " + q.getDato());
        }
    }

    public void mostrarInverso() {
        for (NodoD q = u; q != null; q = q.getAnt()) {
            System.out.println("   " + q.getDato());
        }
    }
}
