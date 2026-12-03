package ypfb.grafo;

import java.io.Serializable;
import ypfb.estructuras.ListaDoble;

public class VerticeG implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nombre;
    private String tipo; // PLANTA, CIUDAD o ESTACION
    private double capacidad;
    private double stock;
    private double stockBase = -1;
    private ListaDoble ady;
    private double latitud;
    private double longitud;
    private boolean ubicado;

    public VerticeG() {
        this.ady = new ListaDoble();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getCapacidad() { return capacidad; }
    public void setCapacidad(double capacidad) { this.capacidad = capacidad; }
    public double getStock() { return stock; }

    public void setStock(double stock) {
        this.stock = stock;
        if (this.stockBase < 0) {
            this.stockBase = stock;
        }
    }

    public double getStockBase() {
        return stockBase >= 0 ? stockBase : stock;
    }

    public void restaurarStockBase() {
        if (stockBase >= 0) {
            this.stock = stockBase;
        }
    }

    public double getPorcentajeStock() {
        return capacidad > 0 ? (stock * 100.0) / capacidad : 0.0;
    }

    public ListaDoble getAdy() { return ady; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public boolean isUbicado() { return ubicado; }

    public void setCoordenadas(double latitud, double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.ubicado = true;
    }

    @Override
    public String toString() {
        return nombre + " (" + tipo + ")";
    }
}
