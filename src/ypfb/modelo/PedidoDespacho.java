package ypfb.modelo;

import java.io.Serializable;

/**
 * Pedido de despacho urgente priorizado en ColaPrioridad por nivel critico de stock (Seccion 1.7.4).
 */
public class PedidoDespacho implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idPedido;
    private final String plantaOrigen;
    private final String destino;
    private final double litrosSolicitados;
    private final double porcentajeStockAlCrear;
    private boolean despachado;

    public PedidoDespacho(String idPedido, String plantaOrigen, String destino,
                          double litrosSolicitados, double porcentajeStockAlCrear) {
        this.idPedido = idPedido;
        this.plantaOrigen = plantaOrigen;
        this.destino = destino;
        this.litrosSolicitados = litrosSolicitados;
        this.porcentajeStockAlCrear = porcentajeStockAlCrear;
        this.despachado = false;
    }

    public String getIdPedido() { return idPedido; }
    public String getPlantaOrigen() { return plantaOrigen; }
    public String getDestino() { return destino; }
    public double getLitrosSolicitados() { return litrosSolicitados; }
    public double getPorcentajeStockAlCrear() { return porcentajeStockAlCrear; }
    public boolean isDespachado() { return despachado; }
    public void setDespachado(boolean despachado) { this.despachado = despachado; }

    @Override
    public String toString() {
        return String.format("%s | %s -> %s | %.0f L | Stock=%.1f%% | %s",
                idPedido, plantaOrigen, destino, litrosSolicitados, porcentajeStockAlCrear,
                despachado ? "ATENDIDO" : "URGENTE");
    }
}
