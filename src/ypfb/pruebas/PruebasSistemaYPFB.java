package ypfb.pruebas;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import ypfb.estructuras.Cola;
import ypfb.estructuras.ColaPrioridad;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.Pila;
import ypfb.grafo.Grafo;
import ypfb.grafo.ResultadoAnalisisGrafo;
import ypfb.grafo.ResultadoMultidestino;
import ypfb.grafo.ResultadoRuta;
import ypfb.modelo.Cisterna;
import ypfb.modelo.Conductor;
import ypfb.modelo.EstadoPenalizacion;
import ypfb.modelo.Incidencia;
import ypfb.modelo.PedidoDespacho;
import ypfb.modelo.Penalizacion;
import ypfb.modelo.TurnoPlanta;
import ypfb.persistencia.PersistenciaSistema;
import ypfb.servicio.SistemaYPFB;
import ypfb.ui.MapaCanvas;
import ypfb.ui.PanelAuditoria;
import ypfb.ui.PanelMapaGrafo;
import ypfb.ui.PanelOperacionesUnificado;

/**
 * Verificacion unitaria, integrada y comparativa experimental de algoritmos
 * en distintos escenarios con semilla reproducible (Objetivo Especifico 8 / Cap III y IV).
 * Sin librerias externas.
 */
public class PruebasSistemaYPFB {

    private static int aprobadas;
    private static int fallidas;

    public static void main(String[] args) {
        ejecutarTodoYComparativa(true);
    }

    public static boolean ejecutarTodoYComparativa(boolean salirConCodigo) {
        aprobadas = 0;
        fallidas = 0;

        System.out.println("=== 1. VERIFICACION DE PRUEBAS UNITARIAS E INTEGRADAS ===");
        probarEstructurasPropias();
        probarAlgoritmosGrafoRutasYMultidestino();
        probarOperacionesPlantaYDeshacer();
        probarArbolesEscalamientoYApelaciones();
        probarPersistenciaYValidacion();
        probarComponentesGraficos();

        System.out.println("\n--- Resumen Pruebas: " + aprobadas + " APROBADAS | " + fallidas + " FALLIDAS ---");

        System.out.println("\n=== 2. COMPARATIVA EXPERIMENTAL DE ALGORITMOS (MISMA SEMILLA = 2026) ===");
        ejecutarComparativaExperimental(2026L);

        if (salirConCodigo && fallidas > 0) {
            System.exit(1);
        }
        return fallidas == 0;
    }

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("   [OK] " + descripcion);
        } else {
            fallidas++;
            System.out.println("   [FALLO] " + descripcion);
        }
    }

    private static void probarEstructurasPropias() {
        Pila pila = new Pila();
        pila.apilar("C1");
        pila.apilar("C2");
        verificar("Pila LIFO apilar, cima y desapilar",
                "C2".equals(pila.cima()) && "C2".equals(pila.desapilar()) && pila.nroElem() == 1);

        Cola cola = new Cola();
        cola.encolar("E1");
        cola.encolar("E2");
        verificar("Cola FIFO encolar, frente y desencolar",
                "E1".equals(cola.frente()) && "E1".equals(cola.desencolar()) && cola.nroElem() == 1);

        ColaPrioridad cp = new ColaPrioridad();
        cp.insertar("Medio", 32.0);
        cp.insertar("Critico", 9.5);
        cp.insertar("Bajo", 17.0);
        verificar("ColaPrioridad ordena y extrae el menor indice de stock primero",
                "Critico".equals(cp.extraerMinimo()) && "Bajo".equals(cp.extraerMinimo()));
    }

    private static void probarAlgoritmosGrafoRutasYMultidestino() {
        SistemaYPFB sys = new SistemaYPFB();
        sys.cargarDatosIniciales();
        Grafo g = sys.mapa().getGrafo();

        verificar("Red nacional de Bolivia conexa (19 vertices: 5 plantas, 9 capitales, 5 estaciones)",
                g.esConexo() && g.nroVertices() == 19);

        ResultadoRuta rDijk = g.buscarRuta("Senkata", "Puerto Suarez", Grafo.DISTANCIA, false);
        ResultadoRuta rCP = g.buscarRutaColaPrioridad("Senkata", "Puerto Suarez", Grafo.DISTANCIA);
        ResultadoRuta rA = g.buscarRuta("Senkata", "Puerto Suarez", Grafo.DISTANCIA, true);

        verificar("Dijkstra clasico, Dijkstra+ColaPrioridad y A* hallan identica distancia optima (1545 km)",
                rDijk != null && rCP != null && rA != null
                && Math.abs(rDijk.getDistanciaKm() - 1545.0) < 0.01
                && Math.abs(rCP.getDistanciaKm() - 1545.0) < 0.01
                && Math.abs(rA.getDistanciaKm() - 1545.0) < 0.01);

        ResultadoAnalisisGrafo prim = g.analizarPrim("Senkata", Grafo.DISTANCIA);
        ResultadoAnalisisGrafo kruskal = g.analizarKruskal(Grafo.DISTANCIA);
        verificar("Prim MST y Kruskal MST obtienen exactamente el mismo peso total de red base",
                prim.getAristasClave().nroElem() == g.nroVertices() - 1
                && kruskal.getAristasClave().nroElem() == g.nroVertices() - 1
                && Math.abs(prim.getTotalPeso() - kruskal.getTotalPeso()) < 0.01);

        ListaDoble destinos = new ListaDoble();
        destinos.adiFin("Santa Cruz");
        destinos.adiFin("Oruro");
        destinos.adiFin("Cochabamba");
        ResultadoMultidestino rm = g.planificarMultidestino("Senkata", destinos, Grafo.DISTANCIA);
        verificar("Heuristica Vecino Mas Cercano + Dijkstra visita Oruro -> Cochabamba -> Santa Cruz",
                rm.isCompleto()
                && "Oruro".equals(rm.getOrdenDestinos().get(0))
                && "Cochabamba".equals(rm.getOrdenDestinos().get(1))
                && "Santa Cruz".equals(rm.getOrdenDestinos().get(2)));

        // Corte vial y recalculo automatico
        sys.mapa().simularCambioYRecalcular("Oruro", "Cochabamba", false, "Senkata", "Cochabamba", Grafo.DISTANCIA);
        ResultadoRuta rRecalc = g.buscarRutaColaPrioridad("Senkata", "Cochabamba", Grafo.DISTANCIA);
        verificar("Recalculo automatico halla ruta alterna tras bloqueo Oruro-Cochabamba (1055 km)",
                rRecalc != null && rRecalc.getRuta() != null && Math.abs(rRecalc.getDistanciaKm() - 1055.0) < 0.01);
        sys.mapa().restaurarCarretera("Oruro", "Cochabamba");

        // Semilla reproducible y red conexa
        g.generarEscenarioConSemilla(777L, true);
        double costo1 = g.buscarRutaColaPrioridad("Senkata", "Yacuiba", Grafo.COSTO).getCostoBs();
        boolean conexa1 = g.esConexo();
        g.generarEscenarioConSemilla(777L, true);
        double costo2 = g.buscarRutaColaPrioridad("Senkata", "Yacuiba", Grafo.COSTO).getCostoBs();
        verificar("Generador de escenarios con semilla es 100% reproducible y mantiene red conexa",
                conexa1 && Math.abs(costo1 - costo2) < 0.001);
        g.restaurarEscenarioBase();
    }

    private static void probarOperacionesPlantaYDeshacer() {
        SistemaYPFB sys = new SistemaYPFB();
        sys.cargarDatosIniciales();

        Cisterna cis2 = sys.planta().buscarCisterna("CIS-02");
        double stockAntes = sys.mapa().getGrafo().buscar("Valle Hermoso").getStock();

        String r1 = sys.planta().llenarCompartimentoCisterna("CIS-02", "Gasolina Especial", 5000, "Valle Hermoso", "Cochabamba");
        String r2 = sys.planta().llenarCompartimentoCisterna("CIS-02", "Diesel Oil", 4000, "Valle Hermoso", "Oruro");

        verificar("Pila LIFO de Cisterna apila compartimentos validando capacidad y descontando stock",
                r1.startsWith("OK:") && r2.startsWith("OK:")
                && Math.abs(cis2.getLitrosCargados() - 9000.0) < 0.01
                && "Diesel Oil".equals(cis2.verTope().getTipoCombustible())
                && Math.abs(sys.mapa().getGrafo().buscar("Valle Hermoso").getStock() - (stockAntes - 9000.0)) < 0.01);

        String undo = sys.planta().deshacerUltimaOperacion();
        verificar("Pila de Historial revierte (deshace LIFO) ultima carga y restituye stock en planta",
                undo.startsWith("DESHECHO:")
                && Math.abs(cis2.getLitrosCargados() - 5000.0) < 0.01
                && "Gasolina Especial".equals(cis2.verTope().getTipoCombustible()));

        TurnoPlanta frente = sys.planta().verPrimerTurno();
        TurnoPlanta atendido = sys.planta().atenderSiguienteTurno();
        verificar("Cola FIFO de turnos respeta orden de llegada y permite deshacer atencion",
                frente != null && atendido != null && frente.getIdTurno().equals(atendido.getIdTurno())
                && sys.planta().deshacerUltimaOperacion().startsWith("DESHECHO:"));

        int nUrg = sys.planta().detectarBajoStockYEncolar("Senkata", 30.0);
        PedidoDespacho desp = sys.planta().extraerYDespacharMasUrgente();
        verificar("ColaPrioridad despacha primero la estacion con menor porcentaje de stock",
                nUrg > 0 && desp != null && desp.isDespachado());
    }

    private static void probarArbolesEscalamientoYApelaciones() {
        SistemaYPFB sys = new SistemaYPFB();
        sys.cargarDatosIniciales();

        Incidencia inc = sys.servicios().registrarViajeDesdeMapa(
                "VIAJE-900", "C002", "Senkata", "Cochabamba", 5000, 462.0, 10.2, true, "");
        Penalizacion pen = inc != null ? sys.servicios().buscarPenalizacionPorIncidencia(inc.getId()) : null;
        boolean bloqSup = pen != null && !sys.servicios().implementarCastigo(pen.getId(), "S001", "Supervisor");
        boolean okGer = pen != null && sys.servicios().implementarCastigo(pen.getId(), "G002", "Gerencia");
        Conductor c2 = sys.servicios().buscarConductor("C002");

        verificar("ArbolEmpleados + ArbolCastigos bloquea supervisor en falta grave y exige Gerencia",
                bloqSup && okGer && c2.getDesempeno() < 100);

        boolean exonerado = pen != null && sys.servicios().liberarCastigoPorJustificacion(
                pen.getId(), "G002", "Derrumbe certificado", "ACTA-ABC-10");
        verificar("Exoneracion valida anula penalizacion y restituye desempeno del conductor",
                exonerado && pen.getEstado() == EstadoPenalizacion.ANULADA && c2.getDesempeno() == 100);
    }

    private static void probarPersistenciaYValidacion() {
        File tmp = new File("datos/test_validacion_ypfb.ser");
        try {
            SistemaYPFB orig = new SistemaYPFB();
            orig.cargarDatosIniciales();
            ResultadoRuta r = orig.mapa().getGrafo().buscarRutaColaPrioridad("Senkata", "Cobija", Grafo.DISTANCIA);
            orig.servicios().guardarResultadoRuta(r);

            PersistenciaSistema.guardar(orig, tmp.getPath());
            SistemaYPFB leido = PersistenciaSistema.cargar(tmp.getPath());

            verificar("Serializacion y validacion preservan grafo, cisternas, colas, pilas y rutas calculadas",
                    leido.mapa().getGrafo().nroVertices() == 19
                    && leido.planta().getCisternas().nroElem() == 4
                    && leido.servicios().getHistorialRutas().nroElem() == 1);

            // Probar que la validacion rechaza stock corrupto
            leido.mapa().getGrafo().getVertice(0).setStock(-500);
            boolean rechazoCorrupto = false;
            try {
                PersistenciaSistema.validarIntegridad(leido);
            } catch (IOException esperado) {
                rechazoCorrupto = true;
            }
            verificar("Validador de persistencia detecta y rechaza datos inconsistentes", rechazoCorrupto);
        } catch (Exception ex) {
            verificar("Persistencia sin excepciones inesperadas (" + ex.getMessage() + ")", false);
        } finally {
            if (tmp.exists()) tmp.delete();
        }
    }

    private static void probarComponentesGraficos() {
        try {
            SistemaYPFB sys = new SistemaYPFB();
            sys.cargarDatosIniciales();
            Runnable noop = () -> {};
            PanelMapaGrafo p1 = new PanelMapaGrafo(sys, noop);
            PanelOperacionesUnificado p2 = new PanelOperacionesUnificado(sys, noop);
            PanelAuditoria p3 = new PanelAuditoria(sys, noop);

            MapaCanvas canvas = new MapaCanvas(sys.mapa().getGrafo());
            canvas.setSize(640, 480);
            BufferedImage bi = new BufferedImage(640, 480, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = bi.createGraphics();
            canvas.paint(g2);
            g2.dispose();

            verificar("Paneles Swing (Mapa, Operaciones+Planta y Auditoria) inicializan y pintan correctamente",
                    p1.getComponentCount() > 0 && p2.getComponentCount() > 0 && p3.getComponentCount() > 0);
        } catch (Exception ex) {
            verificar("Inicializacion grafica fallo: " + ex.getMessage(), false);
        }
    }

    public static void ejecutarComparativaExperimental(long semilla) {
        SistemaYPFB sys = new SistemaYPFB();
        sys.cargarDatosIniciales();
        Grafo g = sys.mapa().getGrafo();

        System.out.println(String.format("   %-24s | %-24s | %9s | %10s | %10s",
                "Escenario", "Algoritmo", "Resultado", "Expandidos", "Tiempo(us)"));
        System.out.println("   ---------------------------------------------------------------------------------------");

        // Escenario 1: Red Base Normal (Senkata -> Puerto Suarez por Distancia)
        compararTresRutas(g, "1. Base (Distancia)", "Senkata", "Puerto Suarez", Grafo.DISTANCIA);

        // Escenario 2: Trafico y Demanda con Semilla Reproducible (por Tiempo)
        g.generarEscenarioConSemilla(semilla, false);
        compararTresRutas(g, "2. Trafico Sem=" + semilla, "Senkata", "Puerto Suarez", Grafo.TIEMPO);

        // Escenario 3: Corte Vial Eje Central (Oruro - Cochabamba bloqueado, por Costo)
        g.restaurarEscenarioBase();
        g.cambiarEstado("Oruro", "Cochabamba", false);
        compararTresRutas(g, "3. Corte Oruro-Cbba", "Senkata", "Santa Cruz", Grafo.COSTO);
        g.restaurarEscenarioBase();

        // Comparativa Prim vs Kruskal
        long t0 = System.nanoTime();
        ResultadoAnalisisGrafo prim = g.analizarPrim("Senkata", Grafo.DISTANCIA);
        long tPrim = System.nanoTime() - t0;

        t0 = System.nanoTime();
        ResultadoAnalisisGrafo kruskal = g.analizarKruskal(Grafo.DISTANCIA);
        long tKruskal = System.nanoTime() - t0;

        System.out.println(String.format("   %-24s | %-24s | %7.0f km | %10d | %10.1f",
                "4. Red Base MST", "Prim MST", prim.getTotalPeso(), prim.getVerticesAlcanzados(), tPrim / 1000.0));
        System.out.println(String.format("   %-24s | %-24s | %7.0f km | %10d | %10.1f",
                "4. Red Base MST", "Kruskal MST (Union-Find)", kruskal.getTotalPeso(), kruskal.getVerticesAlcanzados(), tKruskal / 1000.0));
    }

    private static void compararTresRutas(Grafo g, String etiquetaEscenario, String ori, String des, int crit) {
        ResultadoRuta rClas = g.buscarRuta(ori, des, crit, false);
        ResultadoRuta rCP = g.buscarRutaColaPrioridad(ori, des, crit);
        ResultadoRuta rA = g.buscarRuta(ori, des, crit, true);
        String u = Grafo.unidad(crit);

        imprimirFilaComp(etiquetaEscenario, rClas, u);
        imprimirFilaComp(etiquetaEscenario, rCP, u);
        imprimirFilaComp(etiquetaEscenario, rA, u);
    }

    private static void imprimirFilaComp(String escenario, ResultadoRuta r, String unidad) {
        if (r == null || r.getRuta() == null) return;
        System.out.println(String.format("   %-24s | %-24s | %6.1f %-2s | %10d | %10.1f",
                escenario, r.getAlgoritmo(), r.getTotal(), unidad, r.getExpandidos(), r.getNanos() / 1000.0));
    }
}
