package ypfb.grafo;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Random;
import ypfb.estructuras.Cola;
import ypfb.estructuras.ColaPrioridad;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.Pila;

public class Grafo implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int DISTANCIA = Arista.DISTANCIA;
    public static final int TIEMPO = Arista.TIEMPO;
    public static final int COSTO = Arista.COSTO;
    public static final double INF = Double.MAX_VALUE;

    private final ListaDoble vertices = new ListaDoble();

    public boolean esVacio() { return vertices.esVacia(); }
    public int nroVertices() { return vertices.nroElem(); }

    public int nroAristas() {
        int s = 0;
        NodoD q = vertices.getP();
        while (q != null) {
            s += ((VerticeG) q.getDato()).getAdy().nroElem();
            q = q.getSig();
        }
        return s / 2;
    }

    public VerticeG getVertice(int id) { return (VerticeG) vertices.get(id); }

    public VerticeG buscar(String nombre) {
        if (nombre == null) return null;
        NodoD q = vertices.getP();
        while (q != null) {
            VerticeG v = (VerticeG) q.getDato();
            if (v.getNombre() != null && v.getNombre().equalsIgnoreCase(nombre.trim())) return v;
            q = q.getSig();
        }
        return null;
    }

    public static String nombreCriterio(int criterio) {
        if (criterio == TIEMPO) return "tiempo";
        if (criterio == COSTO) return "costo";
        return "distancia";
    }

    public static String unidad(int criterio) {
        if (criterio == TIEMPO) return "h";
        if (criterio == COSTO) return "Bs";
        return "km";
    }

    public VerticeG adicionarVertice(String nombre, String tipo, double capacidad, double stock) {
        if (buscar(nombre) != null) return null;
        VerticeG v = new VerticeG();
        v.setId(vertices.nroElem());
        v.setNombre(nombre);
        v.setTipo(tipo);
        v.setCapacidad(capacidad);
        v.setStock(stock);
        vertices.adicionar(v);
        return v;
    }

    public Arista buscarArista(VerticeG a, VerticeG b) {
        if (a == null || b == null) return null;
        NodoD q = a.getAdy().getP();
        while (q != null) {
            Arista x = (Arista) q.getDato();
            if (x.getDestino() == b) return x;
            q = q.getSig();
        }
        return null;
    }

    public ListaDoble obtenerVecinos(String nombre) {
        ListaDoble lista = new ListaDoble();
        VerticeG v = buscar(nombre);
        if (v == null) return lista;
        NodoD q = v.getAdy().getP();
        while (q != null) {
            lista.adiFin(q.getDato());
            q = q.getSig();
        }
        return lista;
    }

    private Arista crearArista(VerticeG destino, double dist, double tiempo, double costo) {
        Arista x = new Arista();
        x.setDestino(destino);
        x.setDistancia(dist);
        x.setTiempo(tiempo);
        x.setCosto(costo);
        return x;
    }

    public boolean adicionarArista(String a, String b, double dist, double tiempo, double costo) {
        VerticeG va = buscar(a);
        VerticeG vb = buscar(b);
        if (va == null || vb == null || va == vb || buscarArista(va, vb) != null) return false;
        va.getAdy().adicionar(crearArista(vb, dist, tiempo, costo));
        vb.getAdy().adicionar(crearArista(va, dist, tiempo, costo));
        return true;
    }

    public boolean cambiarEstado(String a, String b, boolean habilitada) {
        VerticeG va = buscar(a);
        VerticeG vb = buscar(b);
        if (va == null || vb == null) return false;
        Arista x = buscarArista(va, vb);
        Arista y = buscarArista(vb, va);
        if (x == null || y == null) return false;
        x.setHabilitada(habilitada);
        y.setHabilitada(habilitada);
        return true;
    }

    public boolean estaHabilitada(String a, String b) {
        VerticeG va = buscar(a);
        VerticeG vb = buscar(b);
        if (va == null || vb == null) return false;
        Arista x = buscarArista(va, vb);
        return x != null && x.isHabilitada();
    }

    public boolean esConexo() {
        return nroVertices() > 0 && nroComponentes() == 1;
    }

    /** Verifica si existe alguna carretera bloqueada en la red. */
    public String obtenerResumenBloqueos() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nroVertices(); i++) {
            VerticeG v = getVertice(i);
            NodoD q = v.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                if (!a.isHabilitada() && v.getId() < a.getDestino().getId()) {
                    if (sb.length() > 0) sb.append("; ");
                    sb.append(v.getNombre()).append("-").append(a.getDestino().getNombre());
                }
                q = q.getSig();
            }
        }
        return sb.toString();
    }

    public void mostrar() {
        for (int i = 0; i < nroVertices(); i++) {
            VerticeG v = getVertice(i);
            System.out.println("   " + v + "  [capacidad=" + v.getCapacidad() + ", stock=" + v.getStock() + "]");
            NodoD q = v.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                System.out.println(String.format("     <-> %-14s %6.0f km  %5.1f h  Bs %6.0f  %s",
                        a.getDestino().getNombre(), a.getDistancia(), a.getTiempo(), a.getCosto(),
                        a.isHabilitada() ? "habilitada" : "BLOQUEADA"));
                q = q.getSig();
            }
        }
    }

    public void BFS(String origen) {
        VerticeG o = buscar(origen);
        if (o == null) return;
        boolean[] vis = new boolean[nroVertices()];
        Cola c = new Cola();
        vis[o.getId()] = true;
        c.adicionar(o);
        while (!c.esVacia()) {
            VerticeG v = (VerticeG) c.eliminar();
            System.out.print(v.getNombre() + "  ");
            NodoD q = v.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG w = a.getDestino();
                if (a.isHabilitada() && !vis[w.getId()]) {
                    vis[w.getId()] = true;
                    c.adicionar(w);
                }
                q = q.getSig();
            }
        }
        System.out.println();
    }

    public void DFS(String origen) {
        VerticeG o = buscar(origen);
        if (o == null) return;
        boolean[] vis = new boolean[nroVertices()];
        DFSR(o, vis);
        System.out.println();
    }

    private void DFSR(VerticeG v, boolean[] vis) {
        vis[v.getId()] = true;
        System.out.print(v.getNombre() + "  ");
        NodoD q = v.getAdy().getP();
        while (q != null) {
            Arista a = (Arista) q.getDato();
            VerticeG w = a.getDestino();
            if (a.isHabilitada() && !vis[w.getId()]) {
                DFSR(w, vis);
            }
            q = q.getSig();
        }
    }

    private void marcarR(VerticeG v, int[] comp, int c) {
        comp[v.getId()] = c;
        NodoD q = v.getAdy().getP();
        while (q != null) {
            Arista a = (Arista) q.getDato();
            VerticeG w = a.getDestino();
            if (a.isHabilitada() && comp[w.getId()] == -1) {
                marcarR(w, comp, c);
            }
            q = q.getSig();
        }
    }

    private int etiquetar(int[] comp) {
        int c = 0;
        for (int i = 0; i < comp.length; i++) {
            if (comp[i] == -1) {
                marcarR(getVertice(i), comp, c);
                c++;
            }
        }
        return c;
    }

    public int nroComponentes() {
        int[] comp = new int[nroVertices()];
        Arrays.fill(comp, -1);
        return etiquetar(comp);
    }

    public void mostrarComponentes() {
        int n = nroVertices();
        int[] comp = new int[n];
        Arrays.fill(comp, -1);
        int c = etiquetar(comp);
        System.out.println("   Componentes conexas: " + c + (c == 1 ? " (RED CONEXA)" : " (ALERTA: ZONAS AISLADAS)"));
        for (int k = 0; k < c; k++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) {
                if (comp[i] == k) sb.append(getVertice(i).getNombre()).append("  ");
            }
            System.out.println("      Zona " + (k + 1) + ": " + sb);
        }
    }

    public int grado(VerticeG v) {
        if (v == null) return 0;
        int g = 0;
        NodoD q = v.getAdy().getP();
        while (q != null) {
            if (((Arista) q.getDato()).isHabilitada()) g++;
            q = q.getSig();
        }
        return g;
    }

    /**
     * Muestra metricas de grado, centralidad de grado, centralidad de cercania
     * y centralidad de intermediacion (Objetivo 3 del PDF).
     */
    public void mostrarGrados() {
        int n = nroVertices();
        double[][] m = floyd(DISTANCIA);
        double[] inter = calcularCentralidadIntermediacion(m);

        System.out.println("   Metricas de Grado y Centralidad de Nodos (Grado, Cercania e Intermediacion):");
        System.out.println(String.format("      %-16s %-9s %5s %11s %11s %11s",
                "Nodo", "Tipo", "Grado", "Cent.Grado", "Cercania", "Intermed."));
        for (int i = 0; i < n; i++) {
            VerticeG v = getVertice(i);
            int g = grado(v);
            double cenGrado = n > 1 ? (double) g / (n - 1) : 0.0;
            double sumaDist = 0.0;
            int alcanzables = 0;
            for (int j = 0; j < n; j++) {
                if (i != j && m[i][j] < INF) {
                    sumaDist += m[i][j];
                    alcanzables++;
                }
            }
            double cercania = (alcanzables > 0 && sumaDist > 0) ? (alcanzables / sumaDist) * 100.0 : 0.0;
            System.out.println(String.format("      %-16s %-9s %5d %11.2f %11.3f %11.2f",
                    v.getNombre(), v.getTipo(), g, cenGrado, cercania, inter[i]));
        }
    }

    private double[] calcularCentralidadIntermediacion(double[][] mDist) {
        int n = nroVertices();
        double[] inter = new double[n];
        if (n < 3) return inter;
        int pares = 0;
        for (int s = 0; s < n; s++) {
            for (int t = s + 1; t < n; t++) {
                if (mDist[s][t] >= INF) continue;
                pares++;
                for (int v = 0; v < n; v++) {
                    if (v == s || v == t) continue;
                    if (mDist[s][v] < INF && mDist[v][t] < INF
                            && Math.abs((mDist[s][v] + mDist[v][t]) - mDist[s][t]) < 1e-6) {
                        inter[v] += 1.0;
                    }
                }
            }
        }
        if (pares > 0) {
            for (int i = 0; i < n; i++) {
                inter[i] = inter[i] / pares;
            }
        }
        return inter;
    }

    public ListaDoble obtenerNodosCriticos() {
        ListaDoble criticos = new ListaDoble();
        int n = nroVertices();
        int base = nroComponentes();
        for (int x = 0; x < n; x++) {
            int[] comp = new int[n];
            Arrays.fill(comp, -1);
            comp[x] = -2;
            if (etiquetar(comp) > base) {
                criticos.adiFin(getVertice(x));
            }
        }
        return criticos;
    }

    public ResultadoAnalisisGrafo analizarBFS(String origen) {
        int n = nroVertices();
        ResultadoAnalisisGrafo res = new ResultadoAnalisisGrafo("BFS", n);
        VerticeG o = buscar(origen);
        if (o == null) return res;

        boolean[] vis = new boolean[n];
        Cola c = new Cola();
        int paso = 1;
        vis[o.getId()] = true;
        c.adicionar(o);
        while (!c.esVacia()) {
            VerticeG u = (VerticeG) c.eliminar();
            res.registrarVisita(u, paso++);
            NodoD q = u.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG w = a.getDestino();
                if (a.isHabilitada() && !vis[w.getId()]) {
                    vis[w.getId()] = true;
                    res.registrarArista(u.getId(), w.getId(), u.getNombre() + " -> " + w.getNombre());
                    c.adicionar(w);
                }
                q = q.getSig();
            }
        }
        return res;
    }

    public ResultadoAnalisisGrafo analizarDFS(String origen) {
        int n = nroVertices();
        ResultadoAnalisisGrafo res = new ResultadoAnalisisGrafo("DFS", n);
        VerticeG o = buscar(origen);
        if (o == null) return res;

        boolean[] vis = new boolean[n];
        int[] paso = {1};
        analizarDFSR(o, vis, res, paso);
        return res;
    }

    private void analizarDFSR(VerticeG u, boolean[] vis, ResultadoAnalisisGrafo res, int[] paso) {
        vis[u.getId()] = true;
        res.registrarVisita(u, paso[0]++);
        NodoD q = u.getAdy().getP();
        while (q != null) {
            Arista a = (Arista) q.getDato();
            VerticeG w = a.getDestino();
            if (a.isHabilitada() && !vis[w.getId()]) {
                res.registrarArista(u.getId(), w.getId(), u.getNombre() + " -> " + w.getNombre());
                analizarDFSR(w, vis, res, paso);
            }
            q = q.getSig();
        }
    }

    public ResultadoAnalisisGrafo analizarPrim(String inicio, int criterio) {
        int n = nroVertices();
        ResultadoAnalisisGrafo res = new ResultadoAnalisisGrafo("Prim MST", n);
        VerticeG vi = buscar(inicio);
        if (vi == null) return res;

        boolean[] en = new boolean[n];
        double[] key = new double[n];
        int[] padre = new int[n];
        for (int i = 0; i < n; i++) { key[i] = INF; padre[i] = -1; }
        key[vi.getId()] = 0;
        double total = 0;
        int paso = 1;

        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!en[i] && key[i] < INF && (u == -1 || key[i] < key[u])) u = i;
            }
            if (u == -1) break;
            en[u] = true;
            VerticeG vu = getVertice(u);
            res.registrarVisita(vu, paso++);
            if (padre[u] != -1) {
                VerticeG vp = getVertice(padre[u]);
                String detalle = String.format("%-14s <-> %-14s %8.1f %s",
                        vp.getNombre(), vu.getNombre(), key[u], unidad(criterio));
                res.registrarArista(padre[u], u, detalle);
                total += key[u];
            }
            NodoD q = vu.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                int w = a.getDestino().getId();
                if (a.isHabilitada() && !en[w] && a.getPeso(criterio) < key[w]) {
                    key[w] = a.getPeso(criterio);
                    padre[w] = u;
                }
                q = q.getSig();
            }
        }
        res.setTotalPeso(total);
        return res;
    }

    /**
     * Arbol de Expansion Minima mediante el algoritmo de Kruskal (Objetivo 3 / Seccion 1.6.3)
     * apoyado en ColaPrioridad propia y conjuntos disjuntos (Union-Find).
     */
    public ResultadoAnalisisGrafo analizarKruskal(int criterio) {
        int n = nroVertices();
        ResultadoAnalisisGrafo res = new ResultadoAnalisisGrafo("Kruskal MST", n);
        if (n == 0) return res;

        ColaPrioridad cpAristas = new ColaPrioridad();
        for (int i = 0; i < n; i++) {
            VerticeG u = getVertice(i);
            for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                VerticeG v = a.getDestino();
                if (a.isHabilitada() && u.getId() < v.getId()) {
                    cpAristas.insertar(new int[]{u.getId(), v.getId()}, a.getPeso(criterio));
                }
            }
        }

        int[] representante = new int[n];
        int[] rango = new int[n];
        boolean[] visitado = new boolean[n];
        for (int i = 0; i < n; i++) representante[i] = i;

        double total = 0;
        int paso = 1;
        while (!cpAristas.esVacia()) {
            double peso = cpAristas.verPrioridadMinima();
            int[] par = (int[]) cpAristas.extraerMinimo();
            int ru = buscarRaizUF(representante, par[0]);
            int rv = buscarRaizUF(representante, par[1]);
            if (ru != rv) {
                unirUF(representante, rango, ru, rv);
                VerticeG vu = getVertice(par[0]);
                VerticeG vv = getVertice(par[1]);
                if (!visitado[par[0]]) {
                    visitado[par[0]] = true;
                    res.registrarVisita(vu, paso++);
                }
                if (!visitado[par[1]]) {
                    visitado[par[1]] = true;
                    res.registrarVisita(vv, paso++);
                }
                String detalle = String.format("%-14s <-> %-14s %8.1f %s",
                        vu.getNombre(), vv.getNombre(), peso, unidad(criterio));
                res.registrarArista(par[0], par[1], detalle);
                total += peso;
            }
        }
        res.setTotalPeso(total);
        return res;
    }

    private int buscarRaizUF(int[] rep, int x) {
        while (rep[x] != x) {
            rep[x] = rep[rep[x]];
            x = rep[x];
        }
        return x;
    }

    private void unirUF(int[] rep, int[] rango, int rx, int ry) {
        if (rango[rx] < rango[ry]) {
            rep[rx] = ry;
        } else if (rango[rx] > rango[ry]) {
            rep[ry] = rx;
        } else {
            rep[ry] = rx;
            rango[rx]++;
        }
    }

    public void mostrarKruskal(int criterio) {
        ResultadoAnalisisGrafo res = analizarKruskal(criterio);
        if (res.getAristasTexto().esVacia()) return;
        System.out.println("   Arbol de expansion minima (Kruskal) por " + nombreCriterio(criterio) + ":");
        for (NodoD q = res.getAristasTexto().getP(); q != null; q = q.getSig()) {
            System.out.println("      " + q.getDato());
        }
        System.out.println(String.format("      Total red base (Kruskal): %.1f %s (aristas: %d)",
                res.getTotalPeso(), unidad(criterio), res.getAristasClave().nroElem()));
    }

    public void mostrarNodosCriticos() {
        ListaDoble criticos = obtenerNodosCriticos();
        System.out.println("   Nodos criticos (puntos de articulacion):");
        if (criticos.esVacia()) {
            System.out.println("      (ninguno)");
            return;
        }
        for (NodoD q = criticos.getP(); q != null; q = q.getSig()) {
            System.out.println("      " + q.getDato());
        }
    }

    // Algoritmo Dijkstra clasico original (preservado intacto)
    private int dijkstra(VerticeG origen, VerticeG destino, int criterio, double[] dist, int[] ant) {
        int n = nroVertices();
        int expandidos = 0;
        boolean[] fijo = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            ant[i] = -1;
        }
        dist[origen.getId()] = 0;
        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!fijo[i] && dist[i] < INF && (u == -1 || dist[i] < dist[u])) u = i;
            }
            if (u == -1) break;
            fijo[u] = true;
            expandidos++;
            if (destino != null && u == destino.getId()) break;
            NodoD q = getVertice(u).getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                int w = a.getDestino().getId();
                if (a.isHabilitada() && !fijo[w]) {
                    double nd = dist[u] + a.getPeso(criterio);
                    if (nd < dist[w]) {
                        dist[w] = nd;
                        ant[w] = u;
                    }
                }
                q = q.getSig();
            }
        }
        return expandidos;
    }

    /**
     * Algoritmo de Dijkstra con Cola de Prioridad propia (Objetivo Especifico 2).
     */
    private int dijkstraColaPrioridad(VerticeG origen, VerticeG destino, int criterio, double[] dist, int[] ant) {
        int n = nroVertices();
        int expandidos = 0;
        boolean[] fijo = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            ant[i] = -1;
        }
        dist[origen.getId()] = 0;
        ColaPrioridad cp = new ColaPrioridad();
        cp.insertar(origen, 0.0);

        while (!cp.esVacia()) {
            VerticeG vu = (VerticeG) cp.extraerMinimo();
            int u = vu.getId();
            if (fijo[u]) continue;
            fijo[u] = true;
            expandidos++;
            if (destino != null && u == destino.getId()) break;

            NodoD q = vu.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG vw = a.getDestino();
                int w = vw.getId();
                if (a.isHabilitada() && !fijo[w]) {
                    double nd = dist[u] + a.getPeso(criterio);
                    if (nd < dist[w]) {
                        dist[w] = nd;
                        ant[w] = u;
                        cp.insertar(vw, nd);
                    }
                }
                q = q.getSig();
            }
        }
        return expandidos;
    }

    public double distanciaMinima(String o, String d, int criterio) {
        VerticeG vo = buscar(o);
        VerticeG vd = buscar(d);
        if (vo == null || vd == null) return INF;
        double[] dist = new double[nroVertices()];
        int[] ant = new int[nroVertices()];
        dijkstra(vo, null, criterio, dist, ant);
        return dist[vd.getId()];
    }

    public static double distanciaRecta(VerticeG a, VerticeG b) {
        double R = 6371.0;
        double f1 = Math.toRadians(a.getLatitud());
        double f2 = Math.toRadians(b.getLatitud());
        double df = f2 - f1;
        double dl = Math.toRadians(b.getLongitud() - a.getLongitud());
        double h = Math.sin(df / 2) * Math.sin(df / 2)
                + Math.cos(f1) * Math.cos(f2) * Math.sin(dl / 2) * Math.sin(dl / 2);
        h = Math.max(0.0, Math.min(1.0, h));
        return 2 * R * Math.asin(Math.sqrt(h));
    }

    private boolean todosUbicados() {
        NodoD q = vertices.getP();
        while (q != null) {
            if (!((VerticeG) q.getDato()).isUbicado()) return false;
            q = q.getSig();
        }
        return true;
    }

    private double factorHeuristica(int criterio) {
        double f = 1;
        double r = INF;
        NodoD q = vertices.getP();
        while (q != null) {
            VerticeG u = (VerticeG) q.getDato();
            NodoD z = u.getAdy().getP();
            while (z != null) {
                Arista a = (Arista) z.getDato();
                if (a.isHabilitada() && a.getDistancia() > 0) {
                    double recta = distanciaRecta(u, a.getDestino());
                    if (recta > 0 && a.getDistancia() / recta < f) f = a.getDistancia() / recta;
                    double ratio = a.getPeso(criterio) / a.getDistancia();
                    if (ratio < r) r = ratio;
                }
                z = z.getSig();
            }
            q = q.getSig();
        }
        if (criterio == DISTANCIA) return f;
        return r == INF ? 0 : f * r;
    }

    private int aEstrella(VerticeG origen, VerticeG destino, int criterio, double[] g, int[] ant) {
        int n = nroVertices();
        boolean[] cerrado = new boolean[n];
        double[] f = new double[n];
        double k = todosUbicados() ? factorHeuristica(criterio) : 0;
        for (int i = 0; i < n; i++) {
            g[i] = INF;
            f[i] = INF;
            ant[i] = -1;
        }
        g[origen.getId()] = 0;
        f[origen.getId()] = k * distanciaRecta(origen, destino);
        int expandidos = 0;
        for (int it = 0; it < n; it++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!cerrado[i] && g[i] < INF && (u == -1 || f[i] < f[u])) u = i;
            }
            if (u == -1) break;
            cerrado[u] = true;
            expandidos++;
            if (u == destino.getId()) break;
            NodoD q = getVertice(u).getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG wv = a.getDestino();
                int w = wv.getId();
                if (a.isHabilitada() && !cerrado[w]) {
                    double ng = g[u] + a.getPeso(criterio);
                    if (ng < g[w]) {
                        g[w] = ng;
                        ant[w] = u;
                        f[w] = ng + k * distanciaRecta(wv, destino);
                    }
                }
                q = q.getSig();
            }
        }
        return expandidos;
    }

    public ResultadoRuta buscarRuta(String o, String d, int criterio, boolean usarAEstrella) {
        return buscarRutaInterna(o, d, criterio, usarAEstrella ? 2 : 0);
    }

    public ResultadoRuta buscarRutaColaPrioridad(String o, String d, int criterio) {
        return buscarRutaInterna(o, d, criterio, 1);
    }

    private ResultadoRuta buscarRutaInterna(String o, String d, int criterio, int modoAlgoritmo) {
        VerticeG vo = buscar(o);
        VerticeG vd = buscar(d);
        if (vo == null || vd == null) return null;
        int n = nroVertices();
        double[] dist = new double[n];
        int[] ant = new int[n];
        ResultadoRuta r = new ResultadoRuta();
        r.setOrigen(vo.getNombre());
        r.setDestino(vd.getNombre());
        r.setCriterio(criterio);

        long t0 = System.nanoTime();
        if (modoAlgoritmo == 2) {
            r.setAlgoritmo("A*");
            r.setExpandidos(aEstrella(vo, vd, criterio, dist, ant));
        } else if (modoAlgoritmo == 1) {
            r.setAlgoritmo("Dijkstra (ColaPrioridad)");
            r.setExpandidos(dijkstraColaPrioridad(vo, vd, criterio, dist, ant));
        } else {
            r.setAlgoritmo("Dijkstra");
            r.setExpandidos(dijkstra(vo, vd, criterio, dist, ant));
        }
        r.setNanos(System.nanoTime() - t0);
        r.setTotal(dist[vd.getId()]);
        if (dist[vd.getId()] != INF) {
            Pila ruta = new Pila();
            double sumKm = 0, sumH = 0, sumBs = 0;
            int k = vd.getId();
            while (k != -1) {
                ruta.adicionar(getVertice(k));
                int prev = ant[k];
                if (prev != -1) {
                    Arista ar = buscarArista(getVertice(prev), getVertice(k));
                    if (ar != null) {
                        sumKm += ar.getDistancia();
                        sumH += ar.getTiempo();
                        sumBs += ar.getCosto();
                    }
                }
                k = prev;
            }
            r.setRuta(ruta);
            r.setDistanciaKm(sumKm);
            r.setTiempoHoras(sumH);
            r.setCostoBs(sumBs);
        }
        return r;
    }

    /**
     * Planificacion de entregas con varios destinos mediante la heuristica
     * de Vecino Mas Cercano apoyada en Dijkstra con Cola de Prioridad (Objetivo 4).
     */
    public ResultadoMultidestino planificarMultidestino(String origen, ListaDoble destinos, int criterio) {
        ResultadoMultidestino res = new ResultadoMultidestino(origen, criterio, nroVertices());
        VerticeG vo = buscar(origen);
        if (vo == null || destinos == null || destinos.esVacia()) {
            res.setCompleto(false);
            return res;
        }

        ListaDoble pendientes = new ListaDoble();
        for (NodoD q = destinos.getP(); q != null; q = q.getSig()) {
            VerticeG vd = buscar(String.valueOf(q.getDato()).trim());
            if (vd != null && vd != vo && !contieneTexto(pendientes, vd.getNombre())) {
                pendientes.adiFin(vd.getNombre());
            }
        }

        String actual = vo.getNombre();
        res.getRecorridoVertices().adiFin(vo);
        double sumKm = 0, sumH = 0, sumBs = 0;
        int sumExp = 0;
        long t0 = System.nanoTime();
        boolean okTodos = true;
        int nroParada = 1;

        while (!pendientes.esVacia()) {
            String mejorDest = null;
            ResultadoRuta mejorTramo = null;
            for (NodoD q = pendientes.getP(); q != null; q = q.getSig()) {
                String cand = (String) q.getDato();
                ResultadoRuta r = buscarRutaColaPrioridad(actual, cand, criterio);
                if (r != null && r.getRuta() != null) {
                    sumExp += r.getExpandidos();
                    if (mejorTramo == null || r.getTotal() < mejorTramo.getTotal()) {
                        mejorTramo = r;
                        mejorDest = cand;
                    }
                }
            }
            if (mejorDest == null || mejorTramo == null) {
                okTodos = false;
                break;
            }

            pendientes.eliminar(mejorDest);
            res.getOrdenDestinos().adiFin(mejorDest);
            VerticeG vDest = buscar(mejorDest);
            if (vDest != null && vDest.getId() < res.getOrdenParadas().length) {
                res.getOrdenParadas()[vDest.getId()] = nroParada;
            }

            // Extraer nodos del tramo sin destruir la pila
            Pila pilaTramo = mejorTramo.getRuta();
            Pila aux = new Pila();
            boolean primero = true;
            while (!pilaTramo.esVacia()) {
                VerticeG pasoV = (VerticeG) pilaTramo.eliminar();
                aux.adicionar(pasoV);
                if (!primero) {
                    res.getRecorridoVertices().adiFin(pasoV);
                }
                primero = false;
            }
            pilaTramo.vaciar(aux);

            sumKm += mejorTramo.getDistanciaKm();
            sumH += mejorTramo.getTiempoHoras();
            sumBs += mejorTramo.getCostoBs();
            res.getTramosDetalle().adiFin(String.format(
                    "Parada #%d: %s -> %s | %s (%.0f km | %.1f h | Bs %.0f)",
                    nroParada, actual, mejorDest, mejorTramo.obtenerSecuenciaTexto(),
                    mejorTramo.getDistanciaKm(), mejorTramo.getTiempoHoras(), mejorTramo.getCostoBs()));

            actual = mejorDest;
            nroParada++;
        }

        res.setNanosTotales(System.nanoTime() - t0);
        res.setDistanciaTotalKm(sumKm);
        res.setTiempoTotalHoras(sumH);
        res.setCostoTotalBs(sumBs);
        res.setExpandidosTotales(sumExp);
        res.setCompleto(okTodos);
        return res;
    }

    private boolean contieneTexto(ListaDoble lista, String nombre) {
        for (NodoD q = lista.getP(); q != null; q = q.getSig()) {
            if (nombre.equalsIgnoreCase(String.valueOf(q.getDato()))) return true;
        }
        return false;
    }

    /**
     * Generador aleatorio de escenarios con semilla reproducible (Cap III / Seccion 1.7.3 / 3.6):
     * Varia trafico/estado de vias (tiempo y costo), demanda (stock) y opcionalmente un bloqueo vial
     * garantizando siempre que la red permanezca conexa antes y despues de simular.
     */
    public String generarEscenarioConSemilla(long semilla, boolean simularBloqueoSeguro) {
        restaurarEscenarioBase();
        StringBuilder sb = new StringBuilder();
        sb.append("Escenario reproducible generado con semilla = ").append(semilla).append("\n");
        sb.append("Validacion previa de red conexa: ").append(esConexo() ? "CONEXA (OK)" : "NO CONEXA").append("\n");

        Random rnd = new Random(semilla);
        int tramosCongestion = 0;
        int estacionesCriticas = 0;

        for (int i = 0; i < nroVertices(); i++) {
            VerticeG u = getVertice(i);
            if (!"PLANTA".equalsIgnoreCase(u.getTipo())) {
                double pct = 0.10 + rnd.nextDouble() * 0.50; // 10% a 60% de stock
                u.setStock(Math.round(u.getCapacidad() * pct));
                if (u.getPorcentajeStock() < 25.0) estacionesCriticas++;
            }
            for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                VerticeG w = a.getDestino();
                if (u.getId() < w.getId()) {
                    Arista espejo = buscarArista(w, u);
                    double factorTrafico = 0.90 + rnd.nextDouble() * 0.70; // 0.90x a 1.60x
                    double factorCosto = 0.95 + rnd.nextDouble() * 0.55;   // 0.95x a 1.50x
                    double nuevoT = Math.max(0.1, Math.round(a.getTiempoBase() * factorTrafico * 10.0) / 10.0);
                    double nuevoC = Math.max(10.0, Math.round(a.getCostoBase() * factorCosto));
                    a.setTiempo(nuevoT);
                    a.setCosto(nuevoC);
                    if (espejo != null) {
                        espejo.setTiempo(nuevoT);
                        espejo.setCosto(nuevoC);
                    }
                    if (factorTrafico >= 1.32) {
                        tramosCongestion++;
                        sb.append(String.format("  • Trafico/mal estado: %s <-> %s (%.1f h -> %.1f h | Bs %.0f)\n",
                                u.getNombre(), w.getNombre(), a.getTiempoBase(), nuevoT, nuevoC));
                    }
                }
            }
        }

        // Si se pide evento de corte aleatorio, solo se aplica si NO desconecta la red (puente seguro)
        if (simularBloqueoSeguro && nroAristas() > 0) {
            ListaDoble candidatos = new ListaDoble();
            for (int i = 0; i < nroVertices(); i++) {
                VerticeG u = getVertice(i);
                for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                    Arista a = (Arista) q.getDato();
                    if (u.getId() < a.getDestino().getId()) {
                        candidatos.adiFin(new String[]{u.getNombre(), a.getDestino().getNombre()});
                    }
                }
            }
            int totalCand = candidatos.nroElem();
            int inicioIdx = rnd.nextInt(Math.max(1, totalCand));
            for (int k = 0; k < totalCand; k++) {
                String[] par = (String[]) candidatos.get((inicioIdx + k) % totalCand);
                cambiarEstado(par[0], par[1], false);
                if (esConexo()) {
                    sb.append("  • Evento bloqueo vial seguro (red sigue conexa): ")
                      .append(par[0]).append(" <-> ").append(par[1]).append("\n");
                    break;
                } else {
                    cambiarEstado(par[0], par[1], true);
                }
            }
        }

        sb.append("Resumen escenario: ").append(tramosCongestion).append(" tramos con trafico alto | ")
          .append(estacionesCriticas).append(" destinos con bajo stock (<25%) | Red conexa: ")
          .append(esConexo() ? "SI" : "NO");
        return sb.toString();
    }

    public void restaurarEscenarioBase() {
        for (int i = 0; i < nroVertices(); i++) {
            VerticeG u = getVertice(i);
            u.restaurarStockBase();
            for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                a.restaurarPesosBase();
                a.setHabilitada(true);
            }
        }
    }

    public double[][] floyd(int criterio) {
        int n = nroVertices();
        double[][] m = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) m[i][j] = (i == j) ? 0 : INF;
        }
        for (int i = 0; i < n; i++) {
            NodoD q = getVertice(i).getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                int j = a.getDestino().getId();
                if (a.isHabilitada() && a.getPeso(criterio) < m[i][j]) m[i][j] = a.getPeso(criterio);
                q = q.getSig();
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (m[i][k] < INF && m[k][j] < INF && m[i][k] + m[k][j] < m[i][j]) {
                        m[i][j] = m[i][k] + m[k][j];
                    }
                }
            }
        }
        return m;
    }

    public void mostrarFloyd(int criterio) {
        int n = nroVertices();
        double[][] m = floyd(criterio);
        System.out.println("   Matriz de caminos minimos (Floyd-Warshall) por " + nombreCriterio(criterio) + ":");
        System.out.print(String.format("   %-8s", ""));
        for (int j = 0; j < n; j++) {
            String nom = getVertice(j).getNombre();
            System.out.print(String.format("%8s", nom.length() > 7 ? nom.substring(0, 7) : nom));
        }
        System.out.println();
        for (int i = 0; i < n; i++) {
            String nom = getVertice(i).getNombre();
            System.out.print(String.format("   %-8s", nom.length() > 7 ? nom.substring(0, 7) : nom));
            for (int j = 0; j < n; j++) {
                System.out.print(m[i][j] == INF ? String.format("%8s", "--") : String.format("%8.1f", m[i][j]));
            }
            System.out.println();
        }
    }

    public void mostrarPrim(String inicio, int criterio) {
        ResultadoAnalisisGrafo res = analizarPrim(inicio, criterio);
        if (res.getVerticesAlcanzados() == 0) return;
        System.out.println("   Arbol de expansion minima (Prim) desde " + inicio + ":");
        for (NodoD q = res.getAristasTexto().getP(); q != null; q = q.getSig()) {
            System.out.println("      " + q.getDato());
        }
        System.out.println(String.format("      Total red base: %.1f %s (nodos alcanzados: %d/%d)",
                res.getTotalPeso(), unidad(criterio), res.getVerticesAlcanzados(), nroVertices()));
    }
}
