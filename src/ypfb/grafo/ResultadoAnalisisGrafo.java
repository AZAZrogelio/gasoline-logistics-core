package ypfb.grafo;

import java.io.Serializable;
import ypfb.estructuras.ListaDoble;

/**
 * Resultado estructurado de algoritmos de analisis del grafo (BFS, DFS, Prim MST).
 * Permite separar la logica de grafos de la interfaz grafica respetando estructuras propias.
 */
public class ResultadoAnalisisGrafo implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String algoritmo;
    private final ListaDoble recorrido;
    private final ListaDoble aristasClave;
    private final ListaDoble aristasTexto;
    private final int[] ordenVisita;
    private double totalPeso;
    private int verticesAlcanzados;

    public ResultadoAnalisisGrafo(String algoritmo, int nroVertices) {
        this.algoritmo = algoritmo;
        this.recorrido = new ListaDoble();
        this.aristasClave = new ListaDoble();
        this.aristasTexto = new ListaDoble();
        this.ordenVisita = new int[Math.max(0, nroVertices)];
    }

    public String getAlgoritmo() { return algoritmo; }
    public ListaDoble getRecorrido() { return recorrido; }
    public ListaDoble getAristasClave() { return aristasClave; }
    public ListaDoble getAristasTexto() { return aristasTexto; }
    public int[] getOrdenVisita() { return ordenVisita; }
    public double getTotalPeso() { return totalPeso; }
    public void setTotalPeso(double totalPeso) { this.totalPeso = totalPeso; }
    public int getVerticesAlcanzados() { return verticesAlcanzados; }
    public void setVerticesAlcanzados(int verticesAlcanzados) { this.verticesAlcanzados = verticesAlcanzados; }

    public void registrarVisita(VerticeG v, int paso) {
        recorrido.adiFin(v);
        if (v != null && v.getId() >= 0 && v.getId() < ordenVisita.length) {
            ordenVisita[v.getId()] = paso;
        }
        verticesAlcanzados++;
    }

    public void registrarArista(int idA, int idB, String detalle) {
        int min = Math.min(idA, idB);
        int max = Math.max(idA, idB);
        aristasClave.adiFin(min + "-" + max);
        if (detalle != null) {
            aristasTexto.adiFin(detalle);
        }
    }
}
