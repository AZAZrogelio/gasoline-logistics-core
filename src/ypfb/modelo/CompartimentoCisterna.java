package ypfb.modelo;

import java.io.Serializable;

/**
 * Carga individual alojada en un compartimento de cisterna (gestionada con Pila LIFO).
 */
public class CompartimentoCisterna implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    private final String tipoCombustible;
    private final double litros;
    private final String plantaOrigen;
    private final String destino;

    public CompartimentoCisterna(int numero, String tipoCombustible, double litros,
                                 String plantaOrigen, String destino) {
        this.numero = numero;
        this.tipoCombustible = tipoCombustible;
        this.litros = litros;
        this.plantaOrigen = plantaOrigen;
        this.destino = destino;
    }

    public int getNumero() { return numero; }
    public String getTipoCombustible() { return tipoCombustible; }
    public double getLitros() { return litros; }
    public String getPlantaOrigen() { return plantaOrigen; }
    public String getDestino() { return destino; }

    @Override
    public String toString() {
        return String.format("Comp#%d | %s | %.0f L | %s -> %s",
                numero, tipoCombustible, litros, plantaOrigen, destino);
    }
}
