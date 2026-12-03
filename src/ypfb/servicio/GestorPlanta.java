package ypfb.servicio;

import java.io.Serializable;
import ypfb.estructuras.Cola;
import ypfb.estructuras.ColaPrioridad;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.Pila;
import ypfb.grafo.Grafo;
import ypfb.grafo.Mapa;
import ypfb.grafo.ResultadoRuta;
import ypfb.grafo.VerticeG;
import ypfb.jerarquia.ArbolEmpleados;
import ypfb.modelo.Cisterna;
import ypfb.modelo.CompartimentoCisterna;
import ypfb.modelo.OperacionHistorial;
import ypfb.modelo.PedidoDespacho;
import ypfb.modelo.TurnoPlanta;
import ypfb.modelo.UsuarioSistema;

/**
 * Modulo de operaciones de planta con Colas y Pilas propias (Objetivos 5 y 6 / Seccion 1.7.4):
 *  1) Cola FIFO para turnos de empleados en planta.
 *  2) Cola FIFO para orden de atencion de camiones cisterna que esperan cargar.
 *  3) ColaPrioridad para priorizar despachos urgentes a estaciones/ciudades con bajo stock.
 *  4) Pila LIFO en cada Cisterna para llenado y vaciado de compartimentos.
 *  5) Pila LIFO de historial de operaciones con opcion real de deshacer (revertir).
 */
public class GestorPlanta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Mapa mapa;
    private final ArbolEmpleados arbolEmpleados;
    private final Servicios servicios;

    private final ListaDoble cisternas = new ListaDoble();
    private final Cola turnosEmpleados = new Cola();
    private final Cola colaCisternasCarga = new Cola();
    private final ColaPrioridad despachosUrgentes = new ColaPrioridad();
    private final Pila historialOperaciones = new Pila();

    private int secTurno = 1;
    private int secPedido = 1;
    private int secOperacion = 1;

    public GestorPlanta(Mapa mapa, ArbolEmpleados arbolEmpleados, Servicios servicios) {
        this.mapa = mapa;
        this.arbolEmpleados = arbolEmpleados;
        this.servicios = servicios;
    }

    public ListaDoble getCisternas() { return cisternas; }
    public Cola getTurnosEmpleados() { return turnosEmpleados; }
    public Cola getColaCisternasCarga() { return colaCisternasCarga; }
    public ColaPrioridad getDespachosUrgentes() { return despachosUrgentes; }
    public Pila getHistorialOperaciones() { return historialOperaciones; }

    // ==================== FLOTA DE CISTERNAS ====================

    public boolean registrarCisterna(Cisterna c) {
        if (c == null || c.getId() == null || buscarCisterna(c.getId()) != null) return false;
        cisternas.adiFin(c);
        return true;
    }

    public Cisterna buscarCisterna(String id) {
        if (id == null) return null;
        for (NodoD q = cisternas.getP(); q != null; q = q.getSig()) {
            Cisterna c = (Cisterna) q.getDato();
            if (c.getId().equalsIgnoreCase(id.trim())) return c;
        }
        return null;
    }

    // ==================== 1. COLA FIFO: TURNOS DE EMPLEADOS ====================

    public TurnoPlanta encolarTurnoEmpleado(String idEmpleado, String planta, String tarea, boolean registrarHistorial) {
        UsuarioSistema u = arbolEmpleados.buscarEmpleado(idEmpleado);
        if (u == null || !u.isActivo()) return null;
        String plantaFinal = (planta == null || planta.isBlank()) ? "Senkata" : planta.trim();
        String tareaFinal = (tarea == null || tarea.isBlank()) ? "Atencion de carga en bahia" : tarea.trim();

        TurnoPlanta turno = new TurnoPlanta("TUR-" + secTurno++, u.getId(), u.getNombre(),
                u.getRol(), plantaFinal, tareaFinal);
        turnosEmpleados.encolar(turno);

        if (registrarHistorial) {
            apilarHistorial(OperacionHistorial.TIPO_ENCOLAR_TURNO,
                    "Turno encolado: " + turno.getIdTurno() + " (" + u.getId() + " en " + plantaFinal + ")",
                    turno.getIdTurno(), u.getId(), 0, true, turno);
            if (servicios != null) {
                servicios.registrarAuditoria(u.getId(), "ENCOLAR_TURNO", turno.toString());
            }
        }
        return turno;
    }

    public TurnoPlanta atenderSiguienteTurno() {
        if (turnosEmpleados.esVacia()) return null;
        TurnoPlanta atendido = (TurnoPlanta) turnosEmpleados.desencolar();
        apilarHistorial(OperacionHistorial.TIPO_ATENDER_TURNO,
                "Turno atendido (FIFO): " + atendido.getIdTurno() + " — " + atendido.getNombreEmpleado(),
                atendido.getIdTurno(), atendido.getEmpleadoId(), 0, true, atendido);
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "ATENDER_TURNO", atendido.toString());
        }
        return atendido;
    }

    public TurnoPlanta verPrimerTurno() {
        return turnosEmpleados.esVacia() ? null : (TurnoPlanta) turnosEmpleados.frente();
    }

    public ListaDoble obtenerTurnosEnOrden() {
        ListaDoble copia = new ListaDoble();
        Cola aux = new Cola();
        while (!turnosEmpleados.esVacia()) {
            Object elem = turnosEmpleados.desencolar();
            copia.adiFin(elem);
            aux.encolar(elem);
        }
        turnosEmpleados.vaciar(aux);
        return copia;
    }

    // ==================== 2. COLA FIFO: CISTERNAS EN ESPERA DE CARGA ====================

    public boolean encolarCisternaCarga(String idCisterna, boolean registrarHistorial) {
        Cisterna c = buscarCisterna(idCisterna);
        if (c == null || estaCisternaEnCola(c.getId())) return false;
        colaCisternasCarga.encolar(c);
        if (registrarHistorial) {
            apilarHistorial(OperacionHistorial.TIPO_ENCOLAR_CISTERNA,
                    "Cisterna encolada en bahia (FIFO): " + c.getId() + " [" + c.getPlaca() + "]",
                    c.getId(), c.getUbicacionActual(), 0, true, c);
            if (servicios != null) {
                servicios.registrarAuditoria("PLANTA", "ENCOLAR_CISTERNA", c.toString());
            }
        }
        return true;
    }

    private boolean estaCisternaEnCola(String idCisterna) {
        boolean existe = false;
        Cola aux = new Cola();
        while (!colaCisternasCarga.esVacia()) {
            Cisterna c = (Cisterna) colaCisternasCarga.desencolar();
            if (c.getId().equalsIgnoreCase(idCisterna)) existe = true;
            aux.encolar(c);
        }
        colaCisternasCarga.vaciar(aux);
        return existe;
    }

    public Cisterna atenderSiguienteCisternaCarga() {
        if (colaCisternasCarga.esVacia()) return null;
        Cisterna c = (Cisterna) colaCisternasCarga.desencolar();
        apilarHistorial(OperacionHistorial.TIPO_ATENDER_CISTERNA,
                "Cisterna ingresada a carga (FIFO): " + c.getId() + " [" + c.getPlaca() + "]",
                c.getId(), c.getUbicacionActual(), 0, true, c);
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "ATENDER_CISTERNA_BAHIA", c.toString());
        }
        return c;
    }

    public Cisterna verPrimeraCisternaCarga() {
        return colaCisternasCarga.esVacia() ? null : (Cisterna) colaCisternasCarga.frente();
    }

    public ListaDoble obtenerColaCisternasEnOrden() {
        ListaDoble copia = new ListaDoble();
        Cola aux = new Cola();
        while (!colaCisternasCarga.esVacia()) {
            Object elem = colaCisternasCarga.desencolar();
            copia.adiFin(elem);
            aux.encolar(elem);
        }
        colaCisternasCarga.vaciar(aux);
        return copia;
    }

    // ==================== 3. COLA DE PRIORIDAD: DESPACHOS URGENTES ====================

    public int detectarBajoStockYEncolar(String plantaPreferida, double umbralPorcentaje) {
        despachosUrgentes.vaciar();
        Grafo g = mapa.getGrafo();
        int agregados = 0;
        for (int i = 0; i < g.nroVertices(); i++) {
            VerticeG v = g.getVertice(i);
            if (!"PLANTA".equalsIgnoreCase(v.getTipo())) {
                double pct = v.getPorcentajeStock();
                if (pct <= umbralPorcentaje) {
                    String plantaOrigen = elegirPlantaMasCercana(v.getNombre(), plantaPreferida);
                    double litrosPedir = Math.min(10000, Math.max(1500, Math.round((v.getCapacidad() * 0.60) - v.getStock())));
                    PedidoDespacho ped = new PedidoDespacho(
                            "PED-" + secPedido++, plantaOrigen, v.getNombre(), litrosPedir, pct);
                    despachosUrgentes.insertar(ped, pct);
                    agregados++;
                }
            }
        }
        return agregados;
    }

    private String elegirPlantaMasCercana(String destino, String plantaRespaldo) {
        Grafo g = mapa.getGrafo();
        String mejorPlanta = (plantaRespaldo != null && !plantaRespaldo.isBlank()) ? plantaRespaldo : "Senkata";
        double mejorDist = Grafo.INF;
        for (int i = 0; i < g.nroVertices(); i++) {
            VerticeG v = g.getVertice(i);
            if ("PLANTA".equalsIgnoreCase(v.getTipo()) && v.getStock() >= 2000) {
                ResultadoRuta r = g.buscarRutaColaPrioridad(v.getNombre(), destino, Grafo.DISTANCIA);
                if (r != null && r.getRuta() != null && r.getDistanciaKm() < mejorDist) {
                    mejorDist = r.getDistanciaKm();
                    mejorPlanta = v.getNombre();
                }
            }
        }
        return mejorPlanta;
    }

    public PedidoDespacho insertarDespachoUrgenteManual(String plantaOrigen, String destino, double litros) {
        VerticeG vo = mapa.getGrafo().buscar(plantaOrigen);
        VerticeG vd = mapa.getGrafo().buscar(destino);
        if (vo == null || vd == null || vo == vd || litros <= 0) return null;
        double pct = vd.getPorcentajeStock();
        PedidoDespacho ped = new PedidoDespacho("PED-" + secPedido++, vo.getNombre(), vd.getNombre(), litros, pct);
        despachosUrgentes.insertar(ped, pct);
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "INSERTAR_PRIORIDAD", ped.toString());
        }
        return ped;
    }

    public PedidoDespacho extraerYDespacharMasUrgente() {
        if (despachosUrgentes.esVacia()) return null;
        PedidoDespacho ped = (PedidoDespacho) despachosUrgentes.extraerMinimo();
        if (ped == null) return null;

        boolean transferido = mapa.transferirCombustible(ped.getPlantaOrigen(), ped.getDestino(), ped.getLitrosSolicitados());
        ped.setDespachado(transferido);

        ResultadoRuta r = mapa.getGrafo().buscarRutaColaPrioridad(ped.getPlantaOrigen(), ped.getDestino(), Grafo.TIEMPO);
        if (r != null && r.getRuta() != null && servicios != null) {
            servicios.guardarResultadoRuta(r);
        }

        if (transferido) {
            apilarHistorial(OperacionHistorial.TIPO_DESPACHO_URGENTE,
                    "Despacho prioritario atendido: " + ped.getIdPedido() + " (" + ped.getPlantaOrigen() + " -> " + ped.getDestino() + ")",
                    ped.getPlantaOrigen(), ped.getDestino(), ped.getLitrosSolicitados(), true, ped);
        }
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "DESPACHAR_URGENTE", ped.toString());
        }
        return ped;
    }

    // ==================== 4. PILA LIFO: COMPARTIMENTOS DE CISTERNA ====================

    public String llenarCompartimentoCisterna(String idCisterna, String tipoCombustible,
                                              double litros, String plantaOrigen, String destino) {
        Cisterna c = buscarCisterna(idCisterna);
        if (c == null) return "ERROR: No existe la cisterna " + idCisterna;
        VerticeG vp = mapa.getGrafo().buscar(plantaOrigen);
        VerticeG vd = mapa.getGrafo().buscar(destino);
        if (vp == null || vd == null) return "ERROR: Planta origen o destino no valido.";
        if (litros <= 0) return "ERROR: Los litros a cargar deben ser mayores a cero.";
        if (!c.verificarCapacidad(litros)) {
            return String.format("CAPACIDAD EXCEDIDA en %s (disponible: %.0f L, compartimentos: %d/%d).",
                    c.getId(), c.getCapacidadDisponible(), c.nroCompartimentosOcupados(), c.getMaxCompartimentos());
        }
        if (vp.getStock() < litros) {
            return String.format("STOCK INSUFICIENTE en %s (stock actual: %.0f L).", vp.getNombre(), vp.getStock());
        }

        int nro = c.nroCompartimentosOcupados() + 1;
        String comb = (tipoCombustible == null || tipoCombustible.isBlank()) ? "Gasolina Especial" : tipoCombustible;
        CompartimentoCisterna comp = new CompartimentoCisterna(nro, comb, litros, vp.getNombre(), vd.getNombre());

        c.apilarCompartimento(comp);
        c.setUbicacionActual(vp.getNombre());
        vp.setStock(vp.getStock() - litros);

        apilarHistorial(OperacionHistorial.TIPO_LLENAR_CISTERNA,
                "Cargado en tope de " + c.getId() + ": " + comp,
                c.getId(), vp.getNombre(), litros, true, comp);
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "LLENAR_COMPARTIMENTO_LIFO", c.getId() + " <- " + comp);
        }
        return "OK: Apilado " + comp + " en " + c.getId();
    }

    public String vaciarCompartimentoCisterna(String idCisterna) {
        Cisterna c = buscarCisterna(idCisterna);
        if (c == null) return "ERROR: No existe la cisterna " + idCisterna;
        CompartimentoCisterna comp = c.desapilarCompartimento();
        if (comp == null) return "AVISO: La cisterna " + c.getId() + " no tiene compartimentos cargados.";

        VerticeG vd = mapa.getGrafo().buscar(comp.getDestino());
        double entregadoReal = 0;
        if (vd != null) {
            double antes = vd.getStock();
            vd.setStock(Math.min(vd.getCapacidad(), antes + comp.getLitros()));
            entregadoReal = vd.getStock() - antes;
            c.setUbicacionActual(vd.getNombre());
        }

        apilarHistorial(OperacionHistorial.TIPO_VACIAR_CISTERNA,
                "Descargado del tope de " + c.getId() + " (LIFO): " + comp,
                c.getId(), comp.getDestino(), entregadoReal, true, comp);
        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "VACIAR_COMPARTIMENTO_LIFO", c.getId() + " -> " + comp);
        }
        return "OK: Desapilado del tope (LIFO) " + comp + " y entregado en " + comp.getDestino();
    }

    // ==================== 5. PILA DE HISTORIAL CON DESHACER (LIFO) ====================

    public void registrarCambioCarretera(String nodoA, String nodoB, boolean estadoPrevio, boolean estadoNuevo) {
        apilarHistorial(OperacionHistorial.TIPO_CAMBIO_CARRETERA,
                "Carretera " + nodoA + " <-> " + nodoB + (estadoNuevo ? " HABILITADA" : " BLOQUEADA"),
                nodoA, nodoB, 0, estadoPrevio, null);
    }

    private void apilarHistorial(String tipo, String desc, String r1, String r2,
                                 double cant, boolean flagPrev, Object respaldo) {
        historialOperaciones.apilar(new OperacionHistorial(
                "HIS-" + secOperacion++, tipo, desc, r1, r2, cant, flagPrev, respaldo));
    }

    public ListaDoble obtenerHistorialDesdeTope() {
        ListaDoble copia = new ListaDoble();
        Pila aux = new Pila();
        while (!historialOperaciones.esVacia()) {
            OperacionHistorial op = (OperacionHistorial) historialOperaciones.desapilar();
            copia.adiFin(op);
            aux.apilar(op);
        }
        historialOperaciones.vaciar(aux);
        return copia;
    }

    /**
     * Deshace (revierte) la ultima accion apilada en la Pila de Historial (Objetivo 6 / 1.7.4).
     */
    public String deshacerUltimaOperacion() {
        if (historialOperaciones.esVacia()) {
            return "AVISO: La pila de historial esta vacia; no hay acciones para deshacer.";
        }
        OperacionHistorial op = (OperacionHistorial) historialOperaciones.desapilar();
        String tipo = op.getTipo();
        String detalleRev;

        if (OperacionHistorial.TIPO_LLENAR_CISTERNA.equals(tipo)) {
            Cisterna c = buscarCisterna(op.getRef1());
            VerticeG vp = mapa.getGrafo().buscar(op.getRef2());
            if (c != null && !c.getCompartimentos().esVacia()) {
                c.desapilarCompartimento();
            }
            if (vp != null) {
                vp.setStock(Math.min(vp.getCapacidad(), vp.getStock() + op.getCantidad()));
            }
            detalleRev = "DESHECHO: Se retiro el compartimento de " + op.getRef1()
                    + " y se devolvieron " + String.format("%.0f", op.getCantidad()) + " L a " + op.getRef2();

        } else if (OperacionHistorial.TIPO_VACIAR_CISTERNA.equals(tipo)) {
            Cisterna c = buscarCisterna(op.getRef1());
            VerticeG vd = mapa.getGrafo().buscar(op.getRef2());
            CompartimentoCisterna respaldo = (CompartimentoCisterna) op.getObjetoRespaldo();
            if (c != null && respaldo != null && c.verificarCapacidad(respaldo.getLitros())) {
                c.apilarCompartimento(respaldo);
            }
            if (vd != null) {
                vd.setStock(Math.max(0, vd.getStock() - op.getCantidad()));
            }
            detalleRev = "DESHECHO: Se re-apilo " + respaldo + " en " + op.getRef1();

        } else if (OperacionHistorial.TIPO_ENCOLAR_TURNO.equals(tipo)) {
            quitarTurnoDeCola(op.getRef1());
            detalleRev = "DESHECHO: Se retiro el turno " + op.getRef1() + " de la cola FIFO.";

        } else if (OperacionHistorial.TIPO_ATENDER_TURNO.equals(tipo)) {
            if (op.getObjetoRespaldo() instanceof TurnoPlanta) {
                reinsertarAlFrenteCola(turnosEmpleados, op.getObjetoRespaldo());
            }
            detalleRev = "DESHECHO: Se restauro el turno " + op.getRef1() + " al frente de la cola FIFO.";

        } else if (OperacionHistorial.TIPO_ENCOLAR_CISTERNA.equals(tipo)) {
            quitarCisternaDeCola(op.getRef1());
            detalleRev = "DESHECHO: Se retiro la cisterna " + op.getRef1() + " de la cola de carga.";

        } else if (OperacionHistorial.TIPO_ATENDER_CISTERNA.equals(tipo)) {
            if (op.getObjetoRespaldo() instanceof Cisterna) {
                reinsertarAlFrenteCola(colaCisternasCarga, op.getObjetoRespaldo());
            }
            detalleRev = "DESHECHO: Se devolvio la cisterna " + op.getRef1() + " al frente de la cola de carga.";

        } else if (OperacionHistorial.TIPO_CAMBIO_CARRETERA.equals(tipo)) {
            mapa.getGrafo().cambiarEstado(op.getRef1(), op.getRef2(), op.isBanderaPrevia());
            detalleRev = "DESHECHO: Carretera " + op.getRef1() + " <-> " + op.getRef2()
                    + " restaurada a " + (op.isBanderaPrevia() ? "HABILITADA." : "BLOQUEADA.");

        } else if (OperacionHistorial.TIPO_DESPACHO_URGENTE.equals(tipo)) {
            VerticeG vp = mapa.getGrafo().buscar(op.getRef1());
            VerticeG vd = mapa.getGrafo().buscar(op.getRef2());
            if (vp != null) vp.setStock(Math.min(vp.getCapacidad(), vp.getStock() + op.getCantidad()));
            if (vd != null) vd.setStock(Math.max(0, vd.getStock() - op.getCantidad()));
            if (op.getObjetoRespaldo() instanceof PedidoDespacho) {
                PedidoDespacho ped = (PedidoDespacho) op.getObjetoRespaldo();
                ped.setDespachado(false);
                despachosUrgentes.insertar(ped, ped.getPorcentajeStockAlCrear());
            }
            detalleRev = "DESHECHO: Se revirtio el despacho urgente hacia " + op.getRef2() + ".";

        } else {
            detalleRev = "DESHECHO: " + op.getDescripcion();
        }

        if (servicios != null) {
            servicios.registrarAuditoria("PLANTA", "DESHACER_HISTORIAL", detalleRev);
        }
        return detalleRev;
    }

    private void reinsertarAlFrenteCola(Cola cola, Object primero) {
        Cola aux = new Cola();
        aux.encolar(primero);
        while (!cola.esVacia()) {
            aux.encolar(cola.desencolar());
        }
        cola.vaciar(aux);
    }

    private void quitarTurnoDeCola(String idTurno) {
        Cola aux = new Cola();
        while (!turnosEmpleados.esVacia()) {
            TurnoPlanta t = (TurnoPlanta) turnosEmpleados.desencolar();
            if (!t.getIdTurno().equalsIgnoreCase(idTurno)) {
                aux.encolar(t);
            }
        }
        turnosEmpleados.vaciar(aux);
    }

    private void quitarCisternaDeCola(String idCisterna) {
        Cola aux = new Cola();
        while (!colaCisternasCarga.esVacia()) {
            Cisterna c = (Cisterna) colaCisternasCarga.desencolar();
            if (!c.getId().equalsIgnoreCase(idCisterna)) {
                aux.encolar(c);
            }
        }
        colaCisternasCarga.vaciar(aux);
    }

    public void mostrarResumenPlanta() {
        System.out.println("\n=== OPERACIONES DE PLANTA (COLAS FIFO, PRIORIDAD Y PILAS LIFO) ===");
        System.out.println("1) Cola FIFO Turnos de Empleados (tam=" + turnosEmpleados.nroElem() + "):");
        turnosEmpleados.mostrar();
        System.out.println("2) Cola FIFO Cisternas esperando carga (tam=" + colaCisternasCarga.nroElem() + "):");
        colaCisternasCarga.mostrar();
        System.out.println("3) Cola de Prioridad Despachos Urgentes (tam=" + despachosUrgentes.nroElem() + "):");
        despachosUrgentes.mostrar();
        System.out.println("4) Flota de Cisternas y Compartimentos (Pila LIFO):");
        for (NodoD q = cisternas.getP(); q != null; q = q.getSig()) {
            Cisterna c = (Cisterna) q.getDato();
            System.out.println("   " + c);
            ListaDoble comps = c.listarDesdeTope();
            int k = 1;
            for (NodoD z = comps.getP(); z != null; z = z.getSig()) {
                System.out.println("      " + (k == 1 ? "[TOPE] " : "  [" + k + "]  ") + z.getDato());
                k++;
            }
        }
        System.out.println("5) Pila de Historial de Operaciones con Deshacer (tam=" + historialOperaciones.nroElem() + "):");
        historialOperaciones.mostrar();
    }
}
