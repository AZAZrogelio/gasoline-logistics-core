package ypfb.app;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.grafo.Grafo;
import ypfb.grafo.ResultadoMultidestino;
import ypfb.modelo.Apelacion;
import ypfb.modelo.Incidencia;
import ypfb.persistencia.PersistenciaSistema;
import ypfb.pruebas.PruebasSistemaYPFB;
import ypfb.servicio.SistemaYPFB;
import ypfb.ui.VentanaPrincipal;

/**
 * SISTEMA INTEGRADO DE DISTRIBUCION DE COMBUSTIBLE Y CONTROL DE PENALIZACIONES - YPFB
 * Universidad Mayor de San Andres - INF131 - Estructura de Datos / Programacion III
 *
 * Punto de entrada principal:
 *  - Por defecto inicia la Interfaz Grafica (Swing) con persistencia serializada (.ser).
 *  - Con "--consola" inicia el menu interactivo de consola.
 *  - Con "--demo" ejecuta la demostracion integrada completa.
 *  - Con "--pruebas" ejecuta las pruebas unitarias/integradas y comparativa experimental.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void titulo(String texto) {
        System.out.println("\n========================================================================");
        System.out.println("  " + texto);
        System.out.println("========================================================================");
    }

    public static void ejecutarDemostracionIntegrada(SistemaYPFB sys) {
        if (sys != null) {
            sys.ejecutarDemostracionIntegrada();
        }
    }

    public static void main(String[] args) {
        boolean modoConsola = false;
        boolean modoDemo = false;
        boolean modoPruebas = false;
        for (String arg : args) {
            if ("--consola".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                modoConsola = true;
            } else if ("--demo".equalsIgnoreCase(arg)) {
                modoDemo = true;
            } else if ("--pruebas".equalsIgnoreCase(arg) || "--test".equalsIgnoreCase(arg)) {
                modoPruebas = true;
            }
        }

        if (modoPruebas) {
            PruebasSistemaYPFB.ejecutarTodoYComparativa(true);
            return;
        }

        SistemaYPFB sys = PersistenciaSistema.cargarOCrearPorDefecto();

        if (modoDemo) {
            ejecutarDemostracionIntegrada(sys);
            return;
        }

        if (modoConsola || GraphicsEnvironment.isHeadless()) {
            ejecutarMenuConsola(sys);
        } else {
            iniciarInterfazGrafica(sys);
        }
    }

    private static void iniciarInterfazGrafica(SistemaYPFB sys) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // Usa el Look & Feel por defecto si Nimbus no esta disponible
            }
            VentanaPrincipal ventana = new VentanaPrincipal(sys, PersistenciaSistema.RUTA_POR_DEFECTO);
            ventana.setVisible(true);
        });
    }

    public static void ejecutarMenuConsola(SistemaYPFB sys) {
        int op;
        do {
            System.out.println("\n================ YPFB UNIFICADO: RUTAS, PLANTA Y PENALIZACIONES ================");
            System.out.println("1. Ejecutar demostracion completa integrada");
            System.out.println("2. Ver red vial y analisis (BFS, DFS, Prim, Kruskal, Floyd, Centralidad, Criticos)");
            System.out.println("3. Consultar ruta optima (Dijkstra Clasico vs ColaPrioridad vs A*)");
            System.out.println("4. Planificar entregas multidestino (Vecino Mas Cercano + Dijkstra)");
            System.out.println("5. Simular corte vial con recalculo automatico / Escenario con semilla");
            System.out.println("6. Operaciones de Planta (Colas FIFO, ColaPrioridad, Pila Cisterna y Deshacer)");
            System.out.println("7. Ver Arbol de Empleados y cadena de mando");
            System.out.println("8. Ver Arbol de Castigos");
            System.out.println("9. Registrar viaje desde el Mapa (evalua incidencia y asigna castigo)");
            System.out.println("10. Implementar castigo (valida jefe inmediato o escalamiento a Gerencia)");
            System.out.println("11. Justificar incidencia / Liberar del castigo");
            System.out.println("12. Presentar / Resolver apelacion");
            System.out.println("13. Ver incidencias, penalizaciones, notificaciones y auditoria");
            System.out.println("14. Ejecutar pruebas unitarias/integradas y comparativa experimental");
            System.out.println("15. Guardar datos (.ser) / Reiniciar datos iniciales");
            System.out.println("0. Guardar y salir");
            op = leerEntero("Opcion: ");

            try {
                switch (op) {
                    case 1:
                        ejecutarDemostracionIntegrada(sys);
                        break;
                    case 2:
                        sys.mapa().mostrarRed();
                        System.out.print("   BFS desde Senkata: ");
                        sys.mapa().getGrafo().BFS("Senkata");
                        System.out.print("   DFS desde Senkata: ");
                        sys.mapa().getGrafo().DFS("Senkata");
                        sys.mapa().getGrafo().mostrarGrados();
                        sys.mapa().getGrafo().mostrarNodosCriticos();
                        sys.mapa().getGrafo().mostrarPrim("Senkata", Grafo.DISTANCIA);
                        sys.mapa().getGrafo().mostrarKruskal(Grafo.DISTANCIA);
                        sys.mapa().getGrafo().mostrarFloyd(Grafo.DISTANCIA);
                        break;
                    case 3: {
                        String o = leerTexto("Origen (ej. Senkata): ");
                        String d = leerTexto("Destino (ej. Santa Cruz): ");
                        int crit = leerEntero("Criterio (1=Distancia, 2=Tiempo, 3=Costo): ");
                        sys.mapa().consultarRuta(o, d, crit, false);
                        sys.mapa().consultarRutaColaPrioridad(o, d, crit);
                        sys.mapa().consultarRuta(o, d, crit, true);
                        break;
                    }
                    case 4: {
                        String ori = leerTexto("Planta origen (ej. Senkata): ");
                        String destTxt = leerTexto("Destinos separados por coma (ej. Oruro, Cochabamba, Sucre): ");
                        int crit = leerEntero("Criterio (1=Distancia, 2=Tiempo, 3=Costo): ");
                        ListaDoble dests = new ListaDoble();
                        for (String p : destTxt.split(",")) {
                            if (!p.trim().isEmpty()) dests.adiFin(p.trim());
                        }
                        ResultadoMultidestino rm = sys.mapa().getGrafo().planificarMultidestino(ori, dests, crit);
                        for (NodoD q = rm.getTramosDetalle().getP(); q != null; q = q.getSig()) {
                            System.out.println("   " + q.getDato());
                        }
                        System.out.println(String.format("   TOTAL: %.0f km | %.1f h | Bs %.0f",
                                rm.getDistanciaTotalKm(), rm.getTiempoTotalHoras(), rm.getCostoTotalBs()));
                        break;
                    }
                    case 5: {
                        boolean modoSemilla = leerSi("¿Generar escenario aleatorio con semilla? (s=semilla / n=corte manual): ");
                        if (modoSemilla) {
                            long sem = leerEntero("Semilla (ej. 2026): ");
                            System.out.println(sys.mapa().getGrafo().generarEscenarioConSemilla(sem, true));
                        } else {
                            String a = leerTexto("Nodo A: ");
                            String b = leerTexto("Nodo B: ");
                            boolean bloquear = leerSi("¿Bloquear carretera? (s=bloquear / n=habilitar): ");
                            System.out.print(sys.mapa().simularCambioYRecalcular(
                                    a, b, !bloquear, "Senkata", "Santa Cruz", Grafo.DISTANCIA));
                        }
                        break;
                    }
                    case 6: {
                        sys.planta().mostrarResumenPlanta();
                        if (leerSi("¿Deshacer ultima operacion de planta? (s/n): ")) {
                            System.out.println("   " + sys.planta().deshacerUltimaOperacion());
                        }
                        break;
                    }
                    case 7:
                        sys.arbolEmpleados().mostrarIndentado(sys.arbolEmpleados().getP(), 1);
                        String idEmp = leerTexto("ID empleado para ver cadena de mando (Enter para omitir): ");
                        if (!idEmp.isEmpty()) sys.arbolEmpleados().mostrarCadenaMando(idEmp);
                        break;
                    case 8:
                        sys.arbolCastigos().mostrarIndentado(sys.arbolCastigos().getP(), 1);
                        break;
                    case 9: {
                        String idV = leerTexto("ID Viaje (ej. VIAJE-201): ");
                        String idC = leerTexto("ID Conductor (ej. C001): ");
                        String ori = leerTexto("Planta origen (ej. Senkata): ");
                        String des = leerTexto("Ciudad destino (ej. Oruro): ");
                        double lit = leerDecimal("Litros transportados: ");
                        double km = leerDecimal("Distancia real recorrida (km): ");
                        double hrs = leerDecimal("Tiempo real empleado (horas): ");
                        boolean comp = leerSi("¿Viaje completado? (s/n): ");
                        String obs = leerTexto("Observacion (opcional): ");
                        Incidencia inc = sys.servicios().registrarViajeDesdeMapa(idV, idC, ori, des, lit, km, hrs, comp, obs);
                        if (inc != null) System.out.println("   Incidencia generada: " + inc);
                        break;
                    }
                    case 10: {
                        sys.servicios().mostrarPenalizaciones();
                        String idP = leerTexto("ID Penalizacion (ej. PEN-1): ");
                        String idJ = leerTexto("ID Jefe que implementa (ej. S001 o G002): ");
                        String obs = leerTexto("Observacion: ");
                        System.out.println(sys.servicios().implementarCastigo(idP, idJ, obs)
                                ? "   Castigo implementado correctamente." : "   No se pudo implementar el castigo.");
                        break;
                    }
                    case 11: {
                        sys.servicios().mostrarPenalizaciones();
                        String idP = leerTexto("ID Penalizacion a liberar (ej. PEN-1): ");
                        String idAut = leerTexto("ID Jefe/Gerente que autoriza liberacion: ");
                        String mot = leerTexto("Motivo de justificacion: ");
                        String ev = leerTexto("Codigo/Referencia de evidencia: ");
                        System.out.println(sys.servicios().liberarCastigoPorJustificacion(idP, idAut, mot, ev)
                                ? "   Conductor liberado del castigo." : "   No se pudo liberar el castigo.");
                        break;
                    }
                    case 12: {
                        boolean esNueva = leerSi("¿Presentar nueva apelacion? (s=presentar / n=resolver): ");
                        if (esNueva) {
                            String idP = leerTexto("ID Penalizacion aprobada: ");
                            String idC = leerTexto("ID Conductor: ");
                            String mot = leerTexto("Motivo: ");
                            String ev = leerTexto("Evidencia: ");
                            Apelacion ap = sys.servicios().presentarApelacion(idP, idC, mot, ev);
                            System.out.println(ap != null ? "   Apelacion registrada: " + ap : "   No se pudo apelar.");
                        } else {
                            sys.servicios().mostrarApelaciones();
                            String idA = leerTexto("ID Apelacion: ");
                            boolean ac = leerSi("¿Aceptar y liberar castigo? (s/n): ");
                            String idRev = leerTexto("ID Revisor (ej. G002): ");
                            String resp = leerTexto("Respuesta: ");
                            System.out.println(sys.servicios().resolverApelacion(idA, ac, idRev, resp)
                                    ? "   Apelacion resuelta." : "   No se pudo resolver.");
                        }
                        break;
                    }
                    case 13:
                        System.out.println("\n--- Incidencias ---");
                        sys.servicios().mostrarIncidencias();
                        System.out.println("\n--- Penalizaciones ---");
                        sys.servicios().mostrarPenalizaciones();
                        System.out.println("\n--- Notificaciones pendientes ---");
                        sys.servicios().procesarNotificaciones();
                        System.out.println("\n--- Auditoria ---");
                        sys.servicios().mostrarAuditoria();
                        sys.servicios().generarReporteGeneral();
                        break;
                    case 14:
                        PruebasSistemaYPFB.ejecutarTodoYComparativa(false);
                        break;
                    case 15:
                        if (leerSi("¿Reiniciar a datos iniciales? (s=reiniciar / n=solo guardar): ")) {
                            sys = PersistenciaSistema.reiniciarPorDefecto(PersistenciaSistema.RUTA_POR_DEFECTO);
                            System.out.println("   Sistema reiniciado a datos iniciales.");
                        } else {
                            PersistenciaSistema.guardar(sys);
                            System.out.println("   Datos guardados en " + PersistenciaSistema.RUTA_POR_DEFECTO);
                        }
                        break;
                    case 0:
                        try {
                            PersistenciaSistema.guardar(sys);
                            System.out.println("Datos guardados en " + PersistenciaSistema.RUTA_POR_DEFECTO + ". Saliendo...");
                        } catch (IOException ex) {
                            System.out.println("Aviso al guardar antes de salir: " + ex.getMessage());
                        }
                        break;
                    default:
                        System.out.println("Opcion no valida.");
                }
            } catch (Exception ex) {
                System.out.println("   Error operativo: " + ex.getMessage());
            }
        } while (op != 0);
    }

    private static String leerTexto(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int leerEntero(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(prompt));
            } catch (NumberFormatException e) {
                System.out.println("   Ingrese un numero entero valido.");
            }
        }
    }

    private static double leerDecimal(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(prompt).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("   Ingrese un numero decimal valido.");
            }
        }
    }

    private static boolean leerSi(String prompt) {
        String r = leerTexto(prompt);
        return r.equalsIgnoreCase("s") || r.equalsIgnoreCase("si");
    }
}
