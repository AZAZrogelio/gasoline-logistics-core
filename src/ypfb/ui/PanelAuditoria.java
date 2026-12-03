package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.grafo.Grafo;
import ypfb.grafo.ResultadoRuta;
import ypfb.modelo.Merito;
import ypfb.modelo.Notificacion;
import ypfb.modelo.RegistroAuditoria;
import ypfb.pruebas.PruebasSistemaYPFB;
import ypfb.servicio.SistemaYPFB;

/**
 * Pestana de resumen general (KPIs), consola visual de reportes/arboles/pruebas,
 * historial de rutas calculadas, notificaciones, meritos y auditoria del sistema.
 */
public class PanelAuditoria extends JPanel {
    private static final long serialVersionUID = 1L;

    private SistemaYPFB sys;
    private final Runnable onCambio;

    private final JLabel lblKpiRed = new JLabel("0 / 0", SwingConstants.CENTER);
    private final JLabel lblKpiEmp = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKpiInc = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKpiPen = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKpiMer = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblKpiNotif = new JLabel("0", SwingConstants.CENTER);

    private final DefaultTableModel modeloNotif;
    private final DefaultTableModel modeloMeritos;
    private final DefaultTableModel modeloAuditoria;
    private final DefaultTableModel modeloRutas;
    private final JTabbedPane tabs = new JTabbedPane();
    private final ConsolaVisual consolaSistema = new ConsolaVisual("Consola del Sistema YPFB");

    public PanelAuditoria(SistemaYPFB sys, Runnable onCambio) {
        this.sys = sys;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        TemaYPFB.aplicarFondoClaro(this);

        // Panel superior de KPIs
        JPanel kpis = new JPanel(new GridLayout(1, 6, 8, 8));
        kpis.setOpaque(false);
        kpis.add(crearTarjetaKpi("Vertices / Rutas", lblKpiRed, TemaYPFB.AZUL_MEDIO));
        kpis.add(crearTarjetaKpi("Empleados Arbol", lblKpiEmp, TemaYPFB.AZUL_OSCURO));
        kpis.add(crearTarjetaKpi("Incidencias", lblKpiInc, TemaYPFB.NARANJA_AVISO));
        kpis.add(crearTarjetaKpi("Penalizaciones", lblKpiPen, TemaYPFB.ROJO_ALERTA));
        kpis.add(crearTarjetaKpi("Meritos", lblKpiMer, TemaYPFB.VERDE_OK));
        kpis.add(crearTarjetaKpi("Notif. Pendientes", lblKpiNotif, TemaYPFB.MORADO_TRAZO));
        add(kpis, BorderLayout.NORTH);

        // Tablas
        modeloNotif = new DefaultTableModel(new String[]{"ID", "Estado", "Categoria", "Destinatario", "Titulo", "Mensaje"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaNotif = new JTable(modeloNotif);
        TemaYPFB.estilizarTabla(tablaNotif);
        instalarRendererEstadoNotif(tablaNotif);

        modeloMeritos = new DefaultTableModel(new String[]{"ID", "Conductor", "Descripcion", "Puntos"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaMeritos = new JTable(modeloMeritos);
        TemaYPFB.estilizarTabla(tablaMeritos);

        modeloAuditoria = new DefaultTableModel(new String[]{"Fecha y Hora", "Usuario", "Accion", "Detalle"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaAuditoria = new JTable(modeloAuditoria);
        TemaYPFB.estilizarTabla(tablaAuditoria);

        modeloRutas = new DefaultTableModel(new String[]{
                "Fecha y Hora", "Algoritmo", "Origen -> Destino", "Criterio", "Camino", "Km", "Horas", "Costo (Bs)", "Expandidos"
        }, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaRutas = new JTable(modeloRutas);
        TemaYPFB.estilizarTabla(tablaRutas);

        // Sub-pestana de Notificaciones
        JPanel pNotif = new JPanel(new BorderLayout(6, 6));
        pNotif.setBackground(TemaYPFB.PANEL_BLANCO);
        pNotif.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pNotif.add(new JScrollPane(tablaNotif), BorderLayout.CENTER);

        JPanel barraNotif = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraNotif.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnProcesar = TemaYPFB.crearBoton("Procesar Notificaciones Pendientes", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        btnProcesar.addActionListener(e -> {
            int n = sys.servicios().procesarYContarNotificaciones();
            onCambio.run();
            JOptionPane.showMessageDialog(this,
                    n > 0 ? "Se procesaron y marcaron como leidas " + n + " notificaciones."
                          : "No habia notificaciones pendientes en la cola.",
                    "Notificaciones", JOptionPane.INFORMATION_MESSAGE);
        });
        barraNotif.add(btnProcesar);
        pNotif.add(barraNotif, BorderLayout.SOUTH);

        JPanel pConsola = crearPanelConsolaSistema();

        tabs.setFont(TemaYPFB.FUENTE_SUBTITULO);
        tabs.addTab("Consola y Reportes", pConsola);
        tabs.addTab("Auditoria del Sistema", new JScrollPane(tablaAuditoria));
        tabs.addTab("Notificaciones", pNotif);
        tabs.addTab("Meritos", new JScrollPane(tablaMeritos));
        tabs.addTab("Rutas Calculadas", new JScrollPane(tablaRutas));

        add(tabs, BorderLayout.CENTER);
        refrescar(sys);
        mostrarReporteEnConsola();
    }

    private JPanel crearPanelConsolaSistema() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(TemaYPFB.FONDO_CLARO);
        p.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barra.setOpaque(false);

        JButton btnReporte = TemaYPFB.crearBoton("Reporte General", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnPlanta = TemaYPFB.crearBoton("Planta (Colas/Pilas)", TemaYPFB.NARANJA_AVISO, Color.WHITE);
        JButton btnArbolEmp = TemaYPFB.crearBoton("Arbol Empleados", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnArbolCas = TemaYPFB.crearBoton("Arbol Castigos", TemaYPFB.MORADO_TRAZO, Color.WHITE);
        JButton btnRedVial = TemaYPFB.crearBoton("Red Vial Completa", TemaYPFB.VERDE_OK, Color.WHITE);
        JButton btnPruebas = TemaYPFB.crearBoton("Pruebas y Comparativa", TemaYPFB.AMARILLO_YPFB, TemaYPFB.AZUL_OSCURO);

        btnReporte.addActionListener(e -> mostrarReporteEnConsola());
        btnPlanta.addActionListener(e -> mostrarPlantaEnConsola());
        btnArbolEmp.addActionListener(e -> mostrarArbolEmpleadosEnConsola());
        btnArbolCas.addActionListener(e -> mostrarArbolCastigosEnConsola());
        btnRedVial.addActionListener(e -> mostrarRedEnConsola());
        btnPruebas.addActionListener(e -> ejecutarPruebasEnConsola());

        barra.add(btnReporte);
        barra.add(btnPlanta);
        barra.add(btnArbolEmp);
        barra.add(btnArbolCas);
        barra.add(btnRedVial);
        barra.add(btnPruebas);

        p.add(barra, BorderLayout.NORTH);
        p.add(consolaSistema, BorderLayout.CENTER);
        return p;
    }

    public void mostrarSalidaDemo(String salida) {
        consolaSistema.setAjusteLinea(true);
        consolaSistema.iniciarBloque("Ejecucion de Demostracion Integrada YPFB", "DEMO OK", TemaYPFB.CONSOLA_VERDE);
        consolaSistema.agregarSalidaColoreada(salida);
        tabs.setSelectedIndex(0);
    }

    private void mostrarReporteEnConsola() {
        consolaSistema.setAjusteLinea(true);
        consolaSistema.iniciarBloque("Reporte General del Sistema YPFB", "REPORTE", TemaYPFB.CONSOLA_CIAN);
        String salida = TemaYPFB.capturarSalida(() -> sys.servicios().generarReporteGeneral());
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void mostrarPlantaEnConsola() {
        consolaSistema.setAjusteLinea(false);
        consolaSistema.iniciarBloque("Operaciones de Planta (Colas FIFO, Prioridad y Pilas LIFO)", "PLANTA", TemaYPFB.CONSOLA_ORO);
        String salida = TemaYPFB.capturarSalida(() -> sys.planta().mostrarResumenPlanta());
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void mostrarArbolEmpleadosEnConsola() {
        consolaSistema.setAjusteLinea(false);
        consolaSistema.iniciarBloque("Estructura Jerarquica — Arbol de Empleados", "ARBOL EMP.", TemaYPFB.CONSOLA_ORO);
        String salida = TemaYPFB.capturarSalida(() ->
                sys.arbolEmpleados().mostrarIndentado(sys.arbolEmpleados().getP(), 1));
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void mostrarArbolCastigosEnConsola() {
        consolaSistema.setAjusteLinea(false);
        consolaSistema.iniciarBloque("Tipificacion de Sanciones — Arbol de Castigos", "CASTIGOS", TemaYPFB.CONSOLA_MORADO);
        String salida = TemaYPFB.capturarSalida(() ->
                sys.arbolCastigos().mostrarIndentado(sys.arbolCastigos().getP(), 1));
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void mostrarRedEnConsola() {
        consolaSistema.setAjusteLinea(false);
        consolaSistema.iniciarBloque("Red Vial Nacional de Bolivia (Grafo Ponderado)", "RED VIAL", TemaYPFB.CONSOLA_VERDE);
        String salida = TemaYPFB.capturarSalida(() -> sys.mapa().mostrarRed());
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void ejecutarPruebasEnConsola() {
        consolaSistema.setAjusteLinea(false);
        consolaSistema.iniciarBloque("Verificacion Unitaria, Integrada y Comparativa Experimental", "PRUEBAS OK", TemaYPFB.CONSOLA_VERDE);
        String salida = TemaYPFB.capturarSalida(() -> PruebasSistemaYPFB.ejecutarTodoYComparativa(false));
        consolaSistema.agregarSalidaColoreada(salida);
    }

    private void instalarRendererEstadoNotif(JTable tabla) {
        tabla.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 11));
                if (!isSelected && value != null) {
                    if ("NUEVA".equals(value.toString())) {
                        lbl.setBackground(new Color(254, 243, 199));
                        lbl.setForeground(new Color(146, 64, 14));
                    } else {
                        lbl.setBackground(new Color(220, 252, 231));
                        lbl.setForeground(TemaYPFB.VERDE_OK.darker());
                    }
                }
                return lbl;
            }
        });
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel valorLabel, Color acento) {
        JPanel card = new JPanel(new BorderLayout(2, 4));
        card.setBackground(TemaYPFB.PANEL_BLANCO);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, acento),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 11));
        lblTit.setForeground(TemaYPFB.TEXTO_SUAVE);

        valorLabel.setFont(new Font(TemaYPFB.FUENTE_TITULO.getFamily(), Font.BOLD, 20));
        valorLabel.setForeground(acento);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    public void refrescar(SistemaYPFB sysActual) {
        this.sys = sysActual;

        int notifPend = sys.servicios().getNotificacionesPendientes().nroElem();
        lblKpiRed.setText(sys.mapa().getGrafo().nroVertices() + " / " + sys.mapa().getGrafo().nroAristas());
        lblKpiEmp.setText(String.valueOf(sys.arbolEmpleados().nelement()));
        lblKpiInc.setText(String.valueOf(sys.servicios().getIncidencias().nroElem()));
        lblKpiPen.setText(String.valueOf(sys.servicios().getPenalizaciones().nroElem()));
        lblKpiMer.setText(String.valueOf(sys.servicios().getMeritos().nroElem()));
        lblKpiNotif.setText(String.valueOf(notifPend));

        modeloNotif.setRowCount(0);
        ListaDoble pendientes = sys.servicios().obtenerNotificacionesPendientes();
        for (NodoD n = pendientes.getFin(); n != null; n = n.getAnt()) {
            Notificacion no = (Notificacion) n.getDato();
            modeloNotif.addRow(new Object[]{
                    no.getId(), "NUEVA",
                    no.getCategoria(), no.getDestinatario(), no.getTitulo(), no.getMensaje()
            });
        }
        for (NodoD n = sys.servicios().getHistorialNotificaciones().getFin(); n != null; n = n.getAnt()) {
            Notificacion no = (Notificacion) n.getDato();
            modeloNotif.addRow(new Object[]{
                    no.getId(), "LEIDA",
                    no.getCategoria(), no.getDestinatario(), no.getTitulo(), no.getMensaje()
            });
        }
        tabs.setTitleAt(2, notifPend > 0 ? "Notificaciones (" + notifPend + " nuevas)" : "Notificaciones");

        modeloMeritos.setRowCount(0);
        for (NodoD n = sys.servicios().getMeritos().getCabecera(); n != null; n = n.getSig()) {
            Merito m = (Merito) n.getDato();
            modeloMeritos.addRow(new Object[]{
                    m.getId(), m.getConductorId(), m.getDescripcion(), "+" + m.getPuntos() + " pts"
            });
        }

        modeloAuditoria.setRowCount(0);
        for (NodoD n = sys.servicios().getAuditoria().getFin(); n != null; n = n.getAnt()) {
            RegistroAuditoria r = (RegistroAuditoria) n.getDato();
            modeloAuditoria.addRow(new Object[]{
                    r.getFecha(), r.getUsuario(), r.getAccion(), r.getDetalle()
            });
        }

        modeloRutas.setRowCount(0);
        ListaDoble histRutas = sys.servicios().getHistorialRutas();
        for (NodoD n = histRutas.getFin(); n != null; n = n.getAnt()) {
            ResultadoRuta r = (ResultadoRuta) n.getDato();
            modeloRutas.addRow(new Object[]{
                    r.getFechaHora(),
                    r.getAlgoritmo(),
                    r.getOrigen() + " -> " + r.getDestino(),
                    Grafo.nombreCriterio(r.getCriterio()).toUpperCase(),
                    r.obtenerSecuenciaTexto(),
                    String.format("%.0f km", r.getDistanciaKm()),
                    String.format("%.1f h", r.getTiempoHoras()),
                    String.format("Bs %.0f", r.getCostoBs()),
                    r.getExpandidos()
            });
        }
        tabs.setTitleAt(4, "Rutas Calculadas (" + histRutas.nroElem() + ")");
    }
}
