package ypfb.modelo;

import java.io.Serializable;

public class ViajeResultado implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String idViaje, conductorId;
    private String origen = "", destino = "", observacion = "";
    private final boolean rutaCumplida, completado;
    private boolean cambioAutorizado, emergencia, errorGps, trafico, corteCarretera;
    private final int retraso; // minutos
    private final double desvio; // km
    private double litrosTransportados;

    public ViajeResultado(String id, String conductor, boolean ruta, int retraso, double desvio, boolean completo) {
        this.idViaje = id;
        this.conductorId = conductor;
        this.rutaCumplida = ruta;
        this.retraso = Math.max(0, retraso);
        this.desvio = Math.max(0, desvio);
        this.completado = completo;
    }

    public String getIdViaje() { return idViaje; }
    public String getConductorId() { return conductorId; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public boolean isRutaCumplida() { return rutaCumplida; }
    public int getRetraso() { return retraso; }
    public double getDesvio() { return desvio; }
    public boolean isCompletado() { return completado; }
    public boolean isCambioAutorizado() { return cambioAutorizado; }
    public boolean isEmergencia() { return emergencia; }
    public boolean isErrorGps() { return errorGps; }
    public boolean isTrafico() { return trafico; }
    public boolean isCorteCarretera() { return corteCarretera; }
    public String getObservacion() { return observacion; }
    public double getLitrosTransportados() { return litrosTransportados; }

    public void setTramo(String origen, String destino, double litros) {
        this.origen = origen;
        this.destino = destino;
        this.litrosTransportados = litros;
    }

    public void setCambioAutorizado(boolean v) { cambioAutorizado = v; }
    public void setEmergencia(boolean v) { emergencia = v; }
    public void setErrorGps(boolean v) { errorGps = v; }
    public void setTrafico(boolean v) { trafico = v; }
    public void setCorteCarretera(boolean v) { corteCarretera = v; }
    public void setObservacion(String v) { observacion = v == null ? "" : v; }

    public boolean tieneExcepcion() {
        return cambioAutorizado || emergencia || errorGps || trafico || corteCarretera;
    }

    public boolean esCorrecto() {
        return esCorrecto(10, 0.5);
    }

    public boolean esCorrecto(int tolRetrasoMin, double tolDesvioKm) {
        return rutaCumplida && retraso <= tolRetrasoMin && desvio <= tolDesvioKm && completado && !tieneExcepcion();
    }
}
