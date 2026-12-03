package ypfb.estructuras;

import java.io.Serializable;

/** Arbol N-ario unilateral base (jefe -> subordinados / categoria -> castigos). */
public class ArbolJerarquia implements Serializable {
    private static final long serialVersionUID = 1L;
    protected VerticeN p; // raiz

    public ArbolJerarquia() {
        p = null;
    }

    public VerticeN getP() { return p; }
    public void setP(VerticeN p) { this.p = p; }
    public boolean esVacio() { return p == null; }

    public void crearRaiz(Object dato) {
        p = new VerticeN(dato);
    }

    public boolean adicionarHijo(Object padre, Object dato) {
        if (esVacio()) {
            System.out.println("Primero cree la raiz");
            return false;
        }
        if (padre == null || dato == null) {
            return false;
        }
        if (buscar(dato) != null) {
            System.out.println("Ya existe " + dato + " en el arbol");
            return false;
        }
        VerticeN vp = buscar(padre);
        if (vp == null) {
            System.out.println("No existe el padre " + padre);
            return false;
        }
        vp.getHijos().adicionar(new VerticeN(dato));
        return true;
    }

    public boolean eliminar(Object dato) {
        if (esVacio() || dato == null) return false;
        if (sonIguales(p.getDato(), dato)) {
            p = null;
            return true;
        }
        VerticeN padre = buscarPadreR(p, dato);
        if (padre == null) return false;
        Nodo h = padre.getHijos().getP();
        while (h != null) {
            VerticeN x = (VerticeN) h.getDato();
            if (sonIguales(x.getDato(), dato)) {
                padre.getHijos().eliminar(x);
                return true;
            }
            h = h.getSig();
        }
        return false;
    }

    public VerticeN buscar(Object dato) {
        return buscarR(p, dato);
    }

    protected VerticeN buscarR(VerticeN q, Object dato) {
        if (q == null || dato == null) return null;
        if (sonIguales(q.getDato(), dato)) return q;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            VerticeN r = buscarR((VerticeN) h.getDato(), dato);
            if (r != null) return r;
            h = h.getSig();
        }
        return null;
    }

    // Como no hay enlace de hijo a padre, se busca bajando desde la raiz
    public VerticeN buscarPadre(Object datoHijo) {
        if (esVacio() || datoHijo == null || sonIguales(p.getDato(), datoHijo)) return null;
        return buscarPadreR(p, datoHijo);
    }

    protected VerticeN buscarPadreR(VerticeN q, Object dato) {
        if (q == null || dato == null) return null;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            VerticeN x = (VerticeN) h.getDato();
            if (sonIguales(x.getDato(), dato)) {
                return q;
            }
            VerticeN r = buscarPadreR(x, dato);
            if (r != null) return r;
            h = h.getSig();
        }
        return null;
    }

    protected boolean sonIguales(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    public int nelement() { return nelementR(p); }
    private int nelementR(VerticeN q) {
        if (q == null) return 0;
        int n = 1;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            n += nelementR((VerticeN) h.getDato());
            h = h.getSig();
        }
        return n;
    }

    public int nroHojas() { return nroHojasR(p); }
    private int nroHojasR(VerticeN q) {
        if (q == null) return 0;
        if (q.esHoja()) return 1;
        int n = 0;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            n += nroHojasR((VerticeN) h.getDato());
            h = h.getSig();
        }
        return n;
    }

    public int altura() { return alturaR(p); }
    private int alturaR(VerticeN q) {
        if (q == null) return 0;
        int max = 0;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            int a = alturaR((VerticeN) h.getDato());
            if (a > max) max = a;
            h = h.getSig();
        }
        return max + 1;
    }

    public int nivel(Object dato) { return nivelR(p, dato, 1); }
    private int nivelR(VerticeN q, Object dato, int nv) {
        if (q == null || dato == null) return -1;
        if (sonIguales(q.getDato(), dato)) return nv;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            int r = nivelR((VerticeN) h.getDato(), dato, nv + 1);
            if (r != -1) return r;
            h = h.getSig();
        }
        return -1;
    }

    // Construye una Pila con el camino desde la raiz (tope) hasta el dato
    public Pila obtenerCaminoDesdeRaiz(Object dato) {
        Pila ruta = new Pila();
        if (!caminoR(p, dato, ruta)) return null;
        return ruta;
    }

    public void mostrarCamino(Object dato) {
        Pila ruta = obtenerCaminoDesdeRaiz(dato);
        if (ruta == null) {
            System.out.println("No existe " + dato);
            return;
        }
        StringBuilder sb = new StringBuilder();
        while (!ruta.esVacia()) {
            VerticeN v = (VerticeN) ruta.eliminar();
            sb.append(v.getDato());
            if (!ruta.esVacia()) sb.append(" > ");
        }
        System.out.println(sb);
    }

    protected boolean caminoR(VerticeN q, Object dato, Pila ruta) {
        if (q == null || dato == null) return false;
        if (sonIguales(q.getDato(), dato)) {
            ruta.adicionar(q);
            return true;
        }
        Nodo h = q.getHijos().getP();
        while (h != null) {
            if (caminoR((VerticeN) h.getDato(), dato, ruta)) {
                ruta.adicionar(q);
                return true;
            }
            h = h.getSig();
        }
        return false;
    }

    public void DFSenPreordenR(VerticeN q) {
        if (q != null) {
            System.out.println("   " + q.getDato());
            Nodo h = q.getHijos().getP();
            while (h != null) {
                DFSenPreordenR((VerticeN) h.getDato());
                h = h.getSig();
            }
        }
    }

    public void DFSenPosordenR(VerticeN q) {
        if (q != null) {
            Nodo h = q.getHijos().getP();
            while (h != null) {
                DFSenPosordenR((VerticeN) h.getDato());
                h = h.getSig();
            }
            System.out.println("   " + q.getDato());
        }
    }

    public void mostrarNivelBFSCola() {
        if (esVacio()) return;
        Cola c = new Cola();
        c.adicionar(p);
        while (!c.esVacia()) {
            VerticeN v = (VerticeN) c.eliminar();
            System.out.println("   " + v.getDato());
            Nodo h = v.getHijos().getP();
            while (h != null) {
                c.adicionar(h.getDato());
                h = h.getSig();
            }
        }
    }

    public void mostrarIndentado(VerticeN q, int nv) {
        if (q != null) {
            StringBuilder sb = new StringBuilder("   ");
            for (int i = 1; i < nv; i++) sb.append("    ");
            if (nv > 1) sb.append("+-- ");
            System.out.println(sb + "" + q.getDato());
            Nodo h = q.getHijos().getP();
            while (h != null) {
                mostrarIndentado((VerticeN) h.getDato(), nv + 1);
                h = h.getSig();
            }
        }
    }
}
