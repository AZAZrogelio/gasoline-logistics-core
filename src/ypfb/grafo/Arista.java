package ypfb.grafo;

import java.io.Serializable;

public class Arista implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int DISTANCIA = 1;
    public static final int TIEMPO = 2;
    public static final int COSTO = 3;

    private VerticeG destino;
    private double distancia; // km
    private double tiempo;    // horas
    private double costo;     // Bs
    private double tiempoBase;
    private double costoBase;
    private boolean habilitada;

    public Arista() {
        this.habilitada = true;
    }

    public VerticeG getDestino() { return destino; }
    public void setDestino(VerticeG destino) { this.destino = destino; }
    public double getDistancia() { return distancia; }
    public void setDistancia(double distancia) { this.distancia = distancia; }

    public double getTiempo() { return tiempo; }
    public void setTiempo(double tiempo) {
        this.tiempo = tiempo;
        if (this.tiempoBase <= 0) {
            this.tiempoBase = tiempo;
        }
    }

    public double getCosto() { return costo; }
    public void setCosto(double costo) {
        this.costo = costo;
        if (this.costoBase <= 0) {
            this.costoBase = costo;
        }
    }

    public double getTiempoBase() {
        return tiempoBase > 0 ? tiempoBase : tiempo;
    }

    public double getCostoBase() {
        return costoBase > 0 ? costoBase : costo;
    }

    public void restaurarPesosBase() {
        if (tiempoBase > 0) this.tiempo = tiempoBase;
        if (costoBase > 0) this.costo = costoBase;
    }

    public boolean isHabilitada() { return habilitada; }
    public void setHabilitada(boolean habilitada) { this.habilitada = habilitada; }

    public double getPeso(int criterio) {
        if (criterio == TIEMPO) return tiempo;
        if (criterio == COSTO) return costo;
        return distancia;
    }
}
