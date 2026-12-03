package ypfb.grafo;

import java.io.Serializable;
import ypfb.estructuras.ListaDoble;

/**
 * Resultado estructurado de la planificacion de entregas con varios destinos
 * mediante la heuristica de Vecino Mas Cercano apoyada en Dijkstra (Objetivo 4).
 */
public class ResultadoMultidestino implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String origen;
    private final int criterio;
    private final ListaDoble ordenDestinos = new ListaDoble();
    private final ListaDoble recorridoVertices = new ListaDoble();
    private final ListaDoble tramosDetalle = new ListaDoble();
    private final int[] ordenParadas;
    private double distanciaTotalKm;
    private double tiempoTotalHoras;
    private double costoTotalBs;
    private int expandidosTotales;
    private long nanosTotales;
    private boolean completo;

    public ResultadoMultidestino(String origen, int criterio, int nroVerticesGrafo) {
        this.origen = origen;
        this.criterio = criterio;
        this.ordenParadas = new int[Math.max(0, nroVerticesGrafo)];
    }

    public String getOrigen() { return origen; }
    public int getCriterio() { return criterio; }
    public ListaDoble getOrdenDestinos() { return ordenDestinos; }
    public ListaDoble getRecorridoVertices() { return recorridoVertices; }
    public ListaDoble getTramosDetalle() { return tramosDetalle; }
    public int[] getOrdenParadas() { return ordenParadas; }

    public double getDistanciaTotalKm() { return distanciaTotalKm; }
    public void setDistanciaTotalKm(double distanciaTotalKm) { this.distanciaTotalKm = distanciaTotalKm; }
    public double getTiempoTotalHoras() { return tiempoTotalHoras; }
    public void setTiempoTotalHoras(double tiempoTotalHoras) { this.tiempoTotalHoras = tiempoTotalHoras; }
    public double getCostoTotalBs() { return costoTotalBs; }
    public void setCostoTotalBs(double costoTotalBs) { this.costoTotalBs = costoTotalBs; }
    public int getExpandidosTotales() { return expandidosTotales; }
    public void setExpandidosTotales(int expandidosTotales) { this.expandidosTotales = expandidosTotales; }
    public long getNanosTotales() { return nanosTotales; }
    public void setNanosTotales(long nanosTotales) { this.nanosTotales = nanosTotales; }
    public boolean isCompleto() { return completo; }
    public void setCompleto(boolean completo) { this.completo = completo; }
}
