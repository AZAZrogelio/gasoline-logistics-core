package ypfb.grafo;

import java.io.Serializable;
import ypfb.estructuras.Pila;

public class Mapa implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String nombre;
    private final Grafo grafo;

    public Mapa(String nombre) {
        this.nombre = nombre;
        this.grafo = new Grafo();
    }

    public String getNombre() { return nombre; }
    public Grafo getGrafo() { return grafo; }

    private void agregarVertice(String nombre, String tipo, double cap, double stock, double lat, double lon) {
        VerticeG v = grafo.adicionarVertice(nombre, tipo, cap, stock);
        if (v != null) v.setCoordenadas(lat, lon);
    }

    public void agregarPlanta(String nombre, double cap, double stock, double lat, double lon) {
        agregarVertice(nombre, "PLANTA", cap, stock, lat, lon);
    }

    public void agregarCiudad(String nombre, double cap, double stock, double lat, double lon) {
        agregarVertice(nombre, "CIUDAD", cap, stock, lat, lon);
    }

    public void agregarEstacion(String nombre, double cap, double stock, double lat, double lon) {
        agregarVertice(nombre, "ESTACION", cap, stock, lat, lon);
    }

    public void conectar(String a, String b, double dist, double tiempo, double costo) {
        grafo.adicionarArista(a, b, dist, tiempo, costo);
    }

    public void mostrarRed() {
        System.out.println("=== " + nombre + " === (" + grafo.nroVertices() + " vertices, " + grafo.nroAristas() + " carreteras)");
        grafo.mostrar();
    }

    public String formatearRuta(Pila ruta) {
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

    public void consultarRuta(String o, String d, int criterio, boolean usarAEstrella) {
        ResultadoRuta r = grafo.buscarRuta(o, d, criterio, usarAEstrella);
        if (r == null || r.getRuta() == null) {
            System.out.println("   No hay ruta disponible de " + o + " a " + d);
            return;
        }
        System.out.println(String.format("   [%s] Ruta optima (%s -> %s, por %s): %s | total=%.1f %s (expandidos=%d)",
                r.getAlgoritmo(), o, d, Grafo.nombreCriterio(criterio),
                formatearRuta(r.getRuta()), r.getTotal(), Grafo.unidad(criterio), r.getExpandidos()));
    }

    public void consultarRutaColaPrioridad(String o, String d, int criterio) {
        ResultadoRuta r = grafo.buscarRutaColaPrioridad(o, d, criterio);
        if (r == null || r.getRuta() == null) {
            System.out.println("   No hay ruta disponible de " + o + " a " + d);
            return;
        }
        System.out.println(String.format("   [%s] Ruta optima (%s -> %s, por %s): %s | total=%.1f %s (expandidos=%d)",
                r.getAlgoritmo(), o, d, Grafo.nombreCriterio(criterio),
                formatearRuta(r.getRuta()), r.getTotal(), Grafo.unidad(criterio), r.getExpandidos()));
    }

    public void simularCorte(String a, String b) {
        if (grafo.cambiarEstado(a, b, false)) {
            System.out.println("   >> Carretera BLOQUEADA: " + a + " - " + b);
            grafo.mostrarComponentes();
        } else {
            System.out.println("   No existe la carretera " + a + " - " + b);
        }
    }

    public void restaurarCarretera(String a, String b) {
        if (grafo.cambiarEstado(a, b, true)) {
            System.out.println("   >> Carretera HABILITADA: " + a + " - " + b);
        }
    }

    /**
     * Simula bloqueo o rehabilitacion y evalua el impacto con recalculo automatico (Objetivo 4 / 1.6.1).
     */
    public String simularCambioYRecalcular(String tramoA, String tramoB, boolean habilitar,
                                           String origenRuta, String destinoRuta, int criterio) {
        ResultadoRuta antes = (origenRuta != null && destinoRuta != null)
                ? grafo.buscarRutaColaPrioridad(origenRuta, destinoRuta, criterio) : null;

        if (!grafo.cambiarEstado(tramoA, tramoB, habilitar)) {
            return "No existe carretera directa entre " + tramoA + " y " + tramoB + ".";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(habilitar ? "Tramo habilitado: " : "Tramo bloqueado: ")
          .append(tramoA).append(" <-> ").append(tramoB).append("\n");
        sb.append("Componentes conexas actuales: ").append(grafo.nroComponentes())
          .append(grafo.esConexo() ? " (RED CONEXA)\n" : " (ALERTA: ZONA AISLADA)\n");

        if (origenRuta != null && destinoRuta != null && !origenRuta.equalsIgnoreCase(destinoRuta)) {
            ResultadoRuta despues = grafo.buscarRutaColaPrioridad(origenRuta, destinoRuta, criterio);
            sb.append("\nRecalculo automatico de ruta (").append(origenRuta).append(" -> ").append(destinoRuta)
              .append(", criterio ").append(Grafo.nombreCriterio(criterio)).append("):\n");
            if (antes != null && antes.getRuta() != null) {
                sb.append(String.format("  Antes  : %s (%.0f km | %.1f h | Bs %.0f)\n",
                        antes.obtenerSecuenciaTexto(), antes.getDistanciaKm(), antes.getTiempoHoras(), antes.getCostoBs()));
            } else {
                sb.append("  Antes  : SIN RUTA HABILITADA\n");
            }
            if (despues != null && despues.getRuta() != null) {
                sb.append(String.format("  Despues: %s (%.0f km | %.1f h | Bs %.0f)\n",
                        despues.obtenerSecuenciaTexto(), despues.getDistanciaKm(), despues.getTiempoHoras(), despues.getCostoBs()));
                if (antes != null && antes.getRuta() != null) {
                    sb.append(String.format("  Impacto: %+.0f km  |  %+.1f h  |  Bs %+.0f\n",
                            despues.getDistanciaKm() - antes.getDistanciaKm(),
                            despues.getTiempoHoras() - antes.getTiempoHoras(),
                            despues.getCostoBs() - antes.getCostoBs()));
                }
            } else {
                sb.append("  Despues: SIN RUTA DISPONIBLE (destino aislado por corte)\n");
            }
        }
        return sb.toString();
    }

    /** Actualiza el stock de combustible en planta origen y destino tras una entrega. */
    public boolean transferirCombustible(String origen, String destino, double litros) {
        VerticeG vo = grafo.buscar(origen);
        VerticeG vd = grafo.buscar(destino);
        if (vo == null || vd == null || vo == vd || litros <= 0) return false;
        if (vo.getStock() < litros) return false;
        vo.setStock(vo.getStock() - litros);
        vd.setStock(Math.min(vd.getCapacidad(), vd.getStock() + litros));
        return true;
    }
}
