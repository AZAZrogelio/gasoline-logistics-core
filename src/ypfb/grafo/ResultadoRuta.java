package ypfb.grafo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import ypfb.estructuras.Pila;

public class ResultadoRuta implements Serializable {
    private static final long serialVersionUID = 1L;
    private String algoritmo;
    private String origen = "";
    private String destino = "";
    private int criterio = Arista.DISTANCIA;
    private String fechaHora = "";
    private Pila ruta;
    private double total;
    private double distanciaKm;
    private double tiempoHoras;
    private double costoBs;
    private int expandidos;
    private long nanos;

    public ResultadoRuta() {
        this.fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getAlgoritmo() { return algoritmo; }
    public void setAlgoritmo(String algoritmo) { this.algoritmo = algoritmo; }
    public String getOrigen() { return origen == null ? "" : origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getDestino() { return destino == null ? "" : destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public int getCriterio() { return criterio; }
    public void setCriterio(int criterio) { this.criterio = criterio; }
    public String getFechaHora() { return fechaHora == null ? "" : fechaHora; }
    public Pila getRuta() { return ruta; }
    public void setRuta(Pila ruta) { this.ruta = ruta; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }
    public double getTiempoHoras() { return tiempoHoras; }
    public void setTiempoHoras(double tiempoHoras) { this.tiempoHoras = tiempoHoras; }
    public double getCostoBs() { return costoBs; }
    public void setCostoBs(double costoBs) { this.costoBs = costoBs; }
    public int getExpandidos() { return expandidos; }
    public void setExpandidos(int expandidos) { this.expandidos = expandidos; }
    public long getNanos() { return nanos; }
    public void setNanos(long nanos) { this.nanos = nanos; }

    /** Formatea la secuencia de nodos usando Pila auxiliar sin vaciar la ruta. */
    public String obtenerSecuenciaTexto() {
        if (ruta == null || ruta.esVacia()) return "(sin ruta)";
        Pila aux = new Pila();
        StringBuilder sb = new StringBuilder();
        while (!ruta.esVacia()) {
            VerticeG v = (VerticeG) ruta.eliminar();
            aux.adicionar(v);
            sb.append(v.getNombre());
            if (!ruta.esVacia()) sb.append(" -> ");
        }
        ruta.vaciar(aux);
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s (%s): %s | %.0f km | %.1f h | Bs %.0f",
                algoritmo, getOrigen(), getDestino(), Grafo.nombreCriterio(criterio),
                obtenerSecuenciaTexto(), distanciaKm, tiempoHoras, costoBs);
    }
}
