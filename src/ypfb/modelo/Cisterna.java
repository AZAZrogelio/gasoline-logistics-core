package ypfb.modelo;

import java.io.Serializable;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.Pila;

/**
 * Camion cisterna cuyos compartimentos se controlan mediante una Pila (LIFO):
 * el ultimo compartimento cargado se descarga primero (Objetivo 6 / Seccion 1.7.4).
 */
public class Cisterna implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String placa;
    private String conductorId;
    private String ubicacionActual;
    private final double capacidadMaximaLitros;
    private final int maxCompartimentos;
    private final Pila compartimentos = new Pila();

    public Cisterna(String id, String placa, String conductorId, String ubicacionActual,
                    double capacidadMaximaLitros, int maxCompartimentos) {
        this.id = id;
        this.placa = placa;
        this.conductorId = conductorId;
        this.ubicacionActual = ubicacionActual;
        this.capacidadMaximaLitros = capacidadMaximaLitros;
        this.maxCompartimentos = Math.max(1, maxCompartimentos);
    }

    public String getId() { return id; }
    public String getPlaca() { return placa; }
    public String getConductorId() { return conductorId; }
    public void setConductorId(String conductorId) { this.conductorId = conductorId; }
    public String getUbicacionActual() { return ubicacionActual; }
    public void setUbicacionActual(String ubicacionActual) { this.ubicacionActual = ubicacionActual; }
    public double getCapacidadMaximaLitros() { return capacidadMaximaLitros; }
    public int getMaxCompartimentos() { return maxCompartimentos; }
    public Pila getCompartimentos() { return compartimentos; }
    public int nroCompartimentosOcupados() { return compartimentos.nroElem(); }

    /** Calcula los litros cargados usando una Pila auxiliar sin alterar el orden LIFO. */
    public double getLitrosCargados() {
        double suma = 0;
        Pila aux = new Pila();
        while (!compartimentos.esVacia()) {
            CompartimentoCisterna c = (CompartimentoCisterna) compartimentos.desapilar();
            suma += c.getLitros();
            aux.apilar(c);
        }
        compartimentos.vaciar(aux);
        return suma;
    }

    public double getCapacidadDisponible() {
        return Math.max(0, capacidadMaximaLitros - getLitrosCargados());
    }

    public boolean verificarCapacidad(double litrosAgregar) {
        return litrosAgregar > 0
                && compartimentos.nroElem() < maxCompartimentos
                && (getLitrosCargados() + litrosAgregar) <= capacidadMaximaLitros;
    }

    public boolean apilarCompartimento(CompartimentoCisterna comp) {
        if (comp == null || !verificarCapacidad(comp.getLitros())) {
            return false;
        }
        compartimentos.apilar(comp);
        return true;
    }

    public CompartimentoCisterna desapilarCompartimento() {
        if (compartimentos.esVacia()) return null;
        return (CompartimentoCisterna) compartimentos.desapilar();
    }

    public CompartimentoCisterna verTope() {
        return compartimentos.esVacia() ? null : (CompartimentoCisterna) compartimentos.cima();
    }

    /** Devuelve los compartimentos desde el TOPE hasta el fondo sin vaciar la Pila. */
    public ListaDoble listarDesdeTope() {
        ListaDoble lista = new ListaDoble();
        Pila aux = new Pila();
        while (!compartimentos.esVacia()) {
            CompartimentoCisterna c = (CompartimentoCisterna) compartimentos.desapilar();
            lista.adiFin(c);
            aux.apilar(c);
        }
        compartimentos.vaciar(aux);
        return lista;
    }

    @Override
    public String toString() {
        return String.format("%s [%s | Cond=%s | Ubic=%s | %.0f/%.0f L | Comp=%d/%d]",
                id, placa, conductorId, ubicacionActual,
                getLitrosCargados(), capacidadMaximaLitros,
                compartimentos.nroElem(), maxCompartimentos);
    }
}
