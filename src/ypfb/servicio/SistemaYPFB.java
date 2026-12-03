package ypfb.servicio;

import java.io.Serializable;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.grafo.Grafo;
import ypfb.grafo.Mapa;
import ypfb.grafo.ResultadoMultidestino;
import ypfb.jerarquia.ArbolCastigos;
import ypfb.jerarquia.ArbolEmpleados;
import ypfb.modelo.Cisterna;
import ypfb.modelo.CompartimentoCisterna;
import ypfb.modelo.Conductor;
import ypfb.modelo.Gerente;
import ypfb.modelo.Incidencia;
import ypfb.modelo.Penalizacion;
import ypfb.modelo.Rol;
import ypfb.modelo.Supervisor;

/** Coordinador general del sistema (Fachada). */
public class SistemaYPFB implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Mapa mapa;
    private final ArbolEmpleados arbolEmpleados;
    private final ArbolCastigos arbolCastigos;
    private final Servicios servicios;
    private GestorPlanta gestorPlanta;

    public SistemaYPFB() {
        this.mapa = new Mapa("Red de Distribucion de Combustible YPFB - Bolivia");
        this.arbolEmpleados = new ArbolEmpleados();
        this.arbolCastigos = new ArbolCastigos();
        this.servicios = new Servicios(mapa, arbolEmpleados, arbolCastigos);
        this.gestorPlanta = new GestorPlanta(mapa, arbolEmpleados, servicios);
    }

    public Mapa mapa() { return mapa; }
    public ArbolEmpleados arbolEmpleados() { return arbolEmpleados; }
    public ArbolCastigos arbolCastigos() { return arbolCastigos; }
    public Servicios servicios() { return servicios; }

    public GestorPlanta planta() {
        if (gestorPlanta == null) {
            gestorPlanta = new GestorPlanta(mapa, arbolEmpleados, servicios);
            inicializarPlantaPorDefecto();
        }
        return gestorPlanta;
    }

    public void cargarDatosIniciales() {
        // 1. Red vial nacional de Bolivia: 9 departamentos + 5 plantas YPFB + 5 estaciones estrategicas
        mapa.agregarPlanta("Senkata",       50000, 40000, -16.54, -68.19);
        mapa.agregarPlanta("Valle Hermoso", 40000, 30000, -17.42, -66.15);
        mapa.agregarPlanta("Palmasola",     45000, 35000, -17.76, -63.12);
        mapa.agregarPlanta("Camiri",        26000, 20000, -20.04, -63.52);
        mapa.agregarPlanta("Villamontes",   28000, 22000, -21.26, -63.47);

        // Capitales de los 9 departamentos de Bolivia
        mapa.agregarCiudad("Cobija",        10000,  3200, -11.03, -68.77); // Pando
        mapa.agregarCiudad("Trinidad",      15000,  4500, -14.83, -64.90); // Beni
        mapa.agregarCiudad("La Paz",        20000,  5000, -16.50, -68.15); // La Paz
        mapa.agregarCiudad("Oruro",         12000,  3000, -17.97, -67.11); // Oruro
        mapa.agregarCiudad("Cochabamba",    25000,  6000, -17.39, -66.16); // Cochabamba
        mapa.agregarCiudad("Santa Cruz",    40000,  9000, -17.78, -63.18); // Santa Cruz
        mapa.agregarCiudad("Potosi",        12000,  2500, -19.58, -65.75); // Potosi
        mapa.agregarCiudad("Sucre",         14000,  3500, -19.03, -65.26); // Chuquisaca
        mapa.agregarCiudad("Tarija",        11000,  2000, -21.53, -64.73); // Tarija

        // Estaciones estrategicas y corredores fronterizos/amazonicos
        mapa.agregarEstacion("Riberalta",     11000,  3000, -11.00, -66.06); // Beni Norte
        mapa.agregarEstacion("Rurrenabaque",   9000,  2600, -14.44, -67.53); // Puerta Amazonia
        mapa.agregarEstacion("Uyuni",          9500,  2800, -20.46, -66.82); // Altiplano Sur
        mapa.agregarEstacion("Puerto Suarez", 14000,  4200, -18.96, -57.80); // Frontera Brasil
        mapa.agregarEstacion("Yacuiba",       13000,  3800, -22.01, -63.68); // Frontera Argentina

        // Red Vial Fundamental de Bolivia (distancia km, tiempo h, costo Bs)
        // Eje Central y Altiplano
        mapa.conectar("Senkata",      "La Paz",          15,   0.4,    60);
        mapa.conectar("Senkata",      "Oruro",          225,   3.8,   880);
        mapa.conectar("La Paz",       "Oruro",          230,   4.0,   900);
        mapa.conectar("Oruro",        "Cochabamba",     210,   3.8,   820);
        mapa.conectar("Cochabamba",   "Valle Hermoso",    6,   0.2,    30);
        mapa.conectar("Cochabamba",   "Santa Cruz",     470,   7.5,  1900);
        mapa.conectar("Santa Cruz",   "Palmasola",       20,   0.5,    80);

        // Eje Norte / Amazonia (La Paz - Beni - Pando - Santa Cruz)
        mapa.conectar("La Paz",       "Rurrenabaque",   410,   8.5,  1750);
        mapa.conectar("Rurrenabaque", "Trinidad",       360,   7.0,  1500);
        mapa.conectar("Rurrenabaque", "Riberalta",      510,   9.5,  2100);
        mapa.conectar("Riberalta",    "Cobija",         445,   8.0,  1850);
        mapa.conectar("Trinidad",     "Riberalta",      650,  11.5,  2600);
        mapa.conectar("Trinidad",     "Santa Cruz",     550,   8.5,  2200);

        // Eje Valles y Sur Andino (Oruro - Potosi - Sucre - Tarija - Uyuni)
        mapa.conectar("Oruro",        "Potosi",         310,   5.5,  1250);
        mapa.conectar("Oruro",        "Uyuni",          315,   5.0,  1280);
        mapa.conectar("Uyuni",        "Potosi",         205,   3.5,   850);
        mapa.conectar("Potosi",       "Sucre",          160,   3.0,   650);
        mapa.conectar("Sucre",        "Cochabamba",     360,   7.0,  1500);
        mapa.conectar("Sucre",        "Santa Cruz",     560,  10.0,  2300);
        mapa.conectar("Potosi",       "Tarija",         380,   7.0,  1550);

        // Eje Chaco y Oriente Fronterizo (Santa Cruz - Camiri - Villamontes - Yacuiba - Puerto Suarez)
        mapa.conectar("Santa Cruz",   "Puerto Suarez",  640,   9.5,  2550);
        mapa.conectar("Santa Cruz",   "Camiri",         370,   6.0,  1480);
        mapa.conectar("Sucre",        "Camiri",         340,   6.5,  1400);
        mapa.conectar("Camiri",       "Villamontes",    175,   2.8,   720);
        mapa.conectar("Villamontes",  "Tarija",         245,   4.5,  1020);
        mapa.conectar("Villamontes",  "Yacuiba",        115,   1.8,   480);
        mapa.conectar("Tarija",       "Yacuiba",        280,   5.0,  1150);

        // 2. Cargar arbol unilateral de castigos
        arbolCastigos.cargarJerarquiaPorDefecto();

        // 3. Cargar arbol unilateral de empleados (Jefe -> Subordinados)
        Gerente gGeneral = new Gerente("G001", "Carlos Mamani (Gerente General)",
                "70000001", "gerencia@ypfb.bo", Rol.GERENTE_GENERAL, "Direccion Nacional");
        Gerente gOperaciones = new Gerente("G002", "Ana Quispe (Gerente Operaciones)",
                "70000002", "operaciones@ypfb.bo", Rol.GERENTE_OPERACIONES, "Logistica y Transporte");
        Supervisor supAltiplano = new Supervisor("S001", "Luis Vargas (Supervisor Altiplano)",
                "70000003", "sup.altiplano@ypfb.bo", "Altiplano");
        Supervisor supOriente = new Supervisor("S002", "Elena Rojas (Supervisor Oriente y Amazonia)",
                "70000004", "sup.oriente@ypfb.bo", "Oriente y Amazonia");
        Supervisor supSur = new Supervisor("S003", "Marco Torrez (Supervisor Valles y Chaco)",
                "70000008", "sup.sur@ypfb.bo", "Valles y Chaco");

        Conductor c1 = new Conductor("C001", "Juan Perez", "70000005", "c1@ypfb.bo", "LP-1023", "2450-YPF");
        Conductor c2 = new Conductor("C002", "Mario Condori", "70000006", "c2@ypfb.bo", "LP-4512", "3180-YPF");
        Conductor c3 = new Conductor("C003", "Pedro Flores", "70000007", "c3@ypfb.bo", "SC-8890", "4120-YPF");
        Conductor c4 = new Conductor("C004", "Diego Salazar", "70000009", "c4@ypfb.bo", "TJ-6410", "5290-YPF");

        arbolEmpleados.crearRaiz(gGeneral);
        arbolEmpleados.adicionarHijo(gGeneral, gOperaciones);
        arbolEmpleados.adicionarHijo(gOperaciones, supAltiplano);
        arbolEmpleados.adicionarHijo(gOperaciones, supOriente);
        arbolEmpleados.adicionarHijo(gOperaciones, supSur);
        arbolEmpleados.adicionarHijo(supAltiplano, c1);
        arbolEmpleados.adicionarHijo(supAltiplano, c2);
        arbolEmpleados.adicionarHijo(supOriente, c3);
        arbolEmpleados.adicionarHijo(supSur, c4);

        servicios.registrarConductor(c1);
        servicios.registrarConductor(c2);
        servicios.registrarConductor(c3);
        servicios.registrarConductor(c4);

        // 4. Inicializar modulo de planta (cisternas, colas FIFO, cola de prioridad y pilas LIFO)
        inicializarPlantaPorDefecto();

        servicios.registrarAuditoria("SISTEMA", "INICIO",
                "Red vial nacional de Bolivia (9 departamentos), arboles N-arios y operaciones de planta (colas/pilas) cargados");
    }

    private void inicializarPlantaPorDefecto() {
        if (!planta().getCisternas().esVacia()) return;

        Cisterna cis1 = new Cisterna("CIS-01", "2450-YPF", "C001", "Senkata",       24000, 4);
        Cisterna cis2 = new Cisterna("CIS-02", "3180-YPF", "C002", "Valle Hermoso", 22000, 3);
        Cisterna cis3 = new Cisterna("CIS-03", "4120-YPF", "C003", "Palmasola",     30000, 4);
        Cisterna cis4 = new Cisterna("CIS-04", "5290-YPF", "C004", "Villamontes",   26000, 4);

        cis1.apilarCompartimento(new CompartimentoCisterna(1, "Gasolina Especial", 6000, "Senkata", "Oruro"));
        cis1.apilarCompartimento(new CompartimentoCisterna(2, "Diesel Oil",        6000, "Senkata", "La Paz"));
        cis3.apilarCompartimento(new CompartimentoCisterna(1, "Diesel Oil",        8000, "Palmasola", "Trinidad"));

        planta().registrarCisterna(cis1);
        planta().registrarCisterna(cis2);
        planta().registrarCisterna(cis3);
        planta().registrarCisterna(cis4);

        planta().encolarTurnoEmpleado("S001", "Senkata", "Control de bahia de carga #1", false);
        planta().encolarTurnoEmpleado("C001", "Senkata", "Despacho corredor Altiplano", false);
        planta().encolarTurnoEmpleado("C002", "Valle Hermoso", "Carga ruta Valles", false);
        planta().encolarTurnoEmpleado("C003", "Palmasola", "Carga ruta Oriente", false);

        planta().encolarCisternaCarga("CIS-02", false);
        planta().encolarCisternaCarga("CIS-04", false);

        planta().detectarBajoStockYEncolar("Senkata", 26.0);
    }

    /**
     * Ejecuta una demostracion integrada completa (Mapa + Multidestino + Planta Colas/Pilas + Empleados + Castigos).
     */
    public void ejecutarDemostracionIntegrada() {
        System.out.println("========================================================================");
        System.out.println("  DEMOSTRACION INTEGRADA: MAPA + PLANTA (COLAS/PILAS) + EMPLEADOS + CASTIGOS");
        System.out.println("========================================================================");

        System.out.println("\n1) ARBOL DE EMPLEADOS (Unilateral: Jefe -> Empleados):");
        arbolEmpleados.mostrarIndentado(arbolEmpleados.getP(), 1);

        System.out.println("\n2) ARBOL DE CASTIGOS (Unilateral: Castigos -> Gravedad -> Sancion):");
        arbolCastigos.mostrarIndentado(arbolCastigos.getP(), 1);

        System.out.println("\n3) CONSULTA DE RUTA OPTIMA EN MAPA (Dijkstra Clasico, Dijkstra+ColaPrioridad y A*):");
        mapa.consultarRuta("Senkata", "Santa Cruz", Grafo.DISTANCIA, false);
        mapa.consultarRutaColaPrioridad("Senkata", "Santa Cruz", Grafo.DISTANCIA);
        mapa.consultarRuta("Senkata", "Santa Cruz", Grafo.DISTANCIA, true);

        System.out.println("\n4) PLANIFICACION MULTIDESTINO (Vecino Mas Cercano + Dijkstra):");
        ListaDoble destinos = new ListaDoble();
        destinos.adiFin("Santa Cruz");
        destinos.adiFin("Oruro");
        destinos.adiFin("Cochabamba");
        destinos.adiFin("Sucre");
        ResultadoMultidestino rm = mapa.getGrafo().planificarMultidestino("Senkata", destinos, Grafo.DISTANCIA);
        for (NodoD q = rm.getTramosDetalle().getP(); q != null; q = q.getSig()) {
            System.out.println("   " + q.getDato());
        }
        System.out.println(String.format("   Total recorrido multidestino: %.0f km | %.1f h | Bs %.0f",
                rm.getDistanciaTotalKm(), rm.getTiempoTotalHoras(), rm.getCostoTotalBs()));

        System.out.println("\n5) OPERACIONES DE PLANTA (Colas FIFO, ColaPrioridad, Pila Cisternas y Deshacer):");
        System.out.println("   " + planta().llenarCompartimentoCisterna("CIS-02", "Gasolina Especial", 5000, "Valle Hermoso", "Cochabamba"));
        System.out.println("   " + planta().deshacerUltimaOperacion());
        planta().mostrarResumenPlanta();

        System.out.println("\n6) CASO A: Incidencia LEVE -> Jefe inmediato (S001) implementa el castigo:");
        String v1 = servicios.siguienteIdViaje();
        Incidencia inc1 = servicios.registrarViajeDesdeMapa(
                v1, "C001", "Senkata", "Oruro", 5000, 225.0, 4.3, true, "");
        System.out.println("   Incidencia detectada: " + inc1);
        Penalizacion pen1 = inc1 != null ? servicios.buscarPenalizacionPorIncidencia(inc1.getId()) : null;
        if (pen1 != null) {
            boolean okLeve = servicios.implementarCastigo(pen1.getId(), "S001", "Confirmado por reporte de planta Oruro");
            System.out.println("   Implementacion de " + pen1.getId() + " por S001: " + (okLeve ? "APROBADA" : "RECHAZADA"));
        }

        System.out.println("\n7) CASO B: Incidencia GRAVE -> Escala al jefe superior (Gerencia G002):");
        String v2 = servicios.siguienteIdViaje();
        Incidencia inc2 = servicios.registrarViajeDesdeMapa(
                v2, "C002", "Senkata", "Cochabamba", 6000, 460.0, 10.1, true, "");
        System.out.println("   Incidencia detectada: " + inc2);
        Penalizacion pen2 = inc2 != null ? servicios.buscarPenalizacionPorIncidencia(inc2.getId()) : null;
        if (pen2 != null) {
            System.out.println("   Intentando implementar " + pen2.getId() + " con supervisor S001 (debe bloquearse por gravedad):");
            servicios.implementarCastigo(pen2.getId(), "S001", "Intento supervisor");
            System.out.println("   Implementando " + pen2.getId() + " con Gerente Operaciones G002 (jefe superior):");
            boolean okGrave = servicios.implementarCastigo(pen2.getId(), "G002", "Autorizado por Gerencia de Operaciones");
            System.out.println("   Implementacion por G002: " + (okGrave ? "APROBADA" : "RECHAZADA"));

            System.out.println("\n8) CASO C: JUSTIFICACION Y LIBERACION DE CASTIGO:");
            boolean liberado = servicios.liberarCastigoPorJustificacion(
                    pen2.getId(), "G002", "Bloqueo de carretera verificado por transito", "ACTA-POLICIAL-88");
            System.out.println("   Castigo liberado: " + (liberado ? "SI" : "NO"));
        }

        System.out.println("\n9) CASO D: CORTE DE CARRETERA CON RECALCULO AUTOMATICO Y JUSTIFICACION:");
        System.out.print(mapa.simularCambioYRecalcular(
                "Oruro", "Cochabamba", false, "Senkata", "Cochabamba", Grafo.DISTANCIA));
        String v3 = servicios.siguienteIdViaje();
        Incidencia inc3 = servicios.registrarViajeDesdeMapa(
                v3, "C001", "Senkata", "Cochabamba", 4000, 1080.0, 20.5, true, "Ruta alterna por Sucre");
        System.out.println("   Incidencia con corte vial activo: " + inc3);
        mapa.restaurarCarretera("Oruro", "Cochabamba");

        System.out.println("\n10) ESTADO FINAL DE PENALIZACIONES Y CONDUCTORES:");
        servicios.mostrarPenalizaciones();
        servicios.generarReporteGeneral();
    }
}
