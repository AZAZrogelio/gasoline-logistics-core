package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.Nodo;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.VerticeN;
import ypfb.grafo.Grafo;
import ypfb.grafo.ResultadoRuta;
import ypfb.modelo.Apelacion;
import ypfb.modelo.Castigo;
import ypfb.modelo.Conductor;
import ypfb.modelo.EstadoPenalizacion;
import ypfb.modelo.Gerente;
import ypfb.modelo.Gravedad;
import ypfb.modelo.Incidencia;
import ypfb.modelo.Penalizacion;
import ypfb.modelo.Supervisor;
import ypfb.modelo.TipoIncidencia;
import ypfb.modelo.UsuarioSistema;
import ypfb.servicio.SistemaYPFB;

/**
 * Panel unificado de operaciones:
 *  - Izquierda: Arbol de Empleados (cadena de mando + ficha del empleado + alta de conductor).
 *  - Arriba-Derecha: Registro de Viaje desde el Mapa + Asignacion de Castigo desde Menu ArbolCastigos.
 *  - Abajo-Derecha: Tabla interactiva de Penalizaciones, Apelaciones e Incidencias con acciones directas.
 */
public class PanelOperacionesUnificado extends JPanel {
    private static final long serialVersionUID = 1L;

    private SistemaYPFB sys;
    private final Runnable onCambio;

    // Izquierda: Arbol de empleados y ficha
    private final JTree arbolEmpUI = new JTree();
    private final JTextArea txtFichaEmp = new JTextArea(6, 24);
    private String empleadoSeleccionadoId = null;

    // Arriba-Centro: Formulario de Viaje
    private final JTextField txtIdViaje = new JTextField("VIAJE-201", 8);
    private final JComboBox<String> cbCondViaje = new JComboBox<>();
    private final JComboBox<String> cbOrigen = new JComboBox<>();
    private final JComboBox<String> cbDestino = new JComboBox<>();
    private final JTextField txtLitros = new JTextField("5000", 6);
    private final JTextField txtKm = new JTextField("225.0", 6);
    private final JTextField txtHoras = new JTextField("3.8", 5);
    private final JCheckBox chkCompletado = new JCheckBox("Completado", true);
    private final JTextField txtObsViaje = new JTextField("", 14);
    private final JLabel lblPlanInfo = new JLabel("Use 'Optimo A*' para cargar distancia/tiempo base.");

    // Arriba-Derecha: Asignar Castigo desde Menu ArbolCastigos
    private final JComboBox<String> cbCondCastigo = new JComboBox<>();
    private final JComboBox<TipoIncidencia> cbTipoInc = new JComboBox<>(TipoIncidencia.values());
    private final JButton btnMenuCastigos = TemaYPFB.crearBoton("Seleccionar Castigo (Arbol) \u25BC", TemaYPFB.AZUL_OSCURO, Color.WHITE);
    private final JLabel lblCastigoElegido = new JLabel("Ningun castigo seleccionado");
    private final JTextField txtMotivoCastigo = new JTextField("", 16);
    private final JComboBox<String> cbJefeCastigo = new JComboBox<>();
    private final JCheckBox chkAplicarYa = new JCheckBox("Aplicar ahora", true);
    private Castigo castigoSeleccionado = null;

    // Abajo-Derecha: Penalizaciones, Apelaciones e Incidencias
    private final JCheckBox chkFiltrarEmp = new JCheckBox("Filtrar por empleado seleccionado", false);
    private final JTabbedPane subTabs = new JTabbedPane();
    private final PanelPlantaOperaciones panelPlanta;

    private final DefaultTableModel modeloPen;
    private final JTable tablaPen;
    private final DefaultTableModel modeloApe;
    private final JTable tablaApe;
    private final DefaultTableModel modeloInc;
    private final JTable tablaInc;

    private final JButton btnImplementar = TemaYPFB.crearBoton("Implementar", TemaYPFB.ROJO_ALERTA, Color.WHITE);
    private final JButton btnLiberar = TemaYPFB.crearBoton("Justificar y Liberar", TemaYPFB.VERDE_OK, Color.WHITE);
    private final JButton btnApelar = TemaYPFB.crearBoton("Apelar", TemaYPFB.NARANJA_AVISO, Color.WHITE);
    private final JButton btnResolverApe = TemaYPFB.crearBoton("Resolver Apelacion", TemaYPFB.MORADO_TRAZO, Color.WHITE);
    private final JButton btnMerito = TemaYPFB.crearBoton("Condonar x Merito", TemaYPFB.AZUL_MEDIO, Color.WHITE);

    public PanelOperacionesUnificado(SistemaYPFB sys, Runnable onCambio) {
        this.sys = sys;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        TemaYPFB.aplicarFondoClaro(this);

        // Tablas
        modeloPen = new DefaultTableModel(
                new String[]{"ID", "Conductor", "Castigo", "Gravedad", "Estado", "Jefe Inm.", "Escala", "Puntos", "Observacion"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPen = new JTable(modeloPen);
        TemaYPFB.estilizarTabla(tablaPen);
        instalarRendererEstadoPenalizacion();
        tablaPen.getSelectionModel().addListSelectionListener(e -> actualizarEstadoBotonesPenalizacion());

        modeloApe = new DefaultTableModel(
                new String[]{"ID", "Penalizacion", "Conductor", "Estado", "Motivo", "Evidencia", "Revisor", "Respuesta"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaApe = new JTable(modeloApe);
        TemaYPFB.estilizarTabla(tablaApe);

        modeloInc = new DefaultTableModel(
                new String[]{"ID", "Conductor", "Viaje", "Tipo", "Gravedad", "Estado", "Descripcion", "Justificacion"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaInc = new JTable(modeloInc);
        TemaYPFB.estilizarTabla(tablaInc);

        // Construir regiones
        this.panelPlanta = new PanelPlantaOperaciones(sys, onCambio);
        JPanel panelIzquierdo = crearPanelEmpleados();
        JPanel panelSuperiorDer = crearPanelViajeYCastigo();
        JPanel panelInferiorDer = crearPanelPenalizacionesYApelaciones();

        panelSuperiorDer.setMinimumSize(new Dimension(480, 215));

        JSplitPane splitViajesCastigos = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelSuperiorDer, panelInferiorDer);
        splitViajesCastigos.setResizeWeight(0.45);
        splitViajesCastigos.setContinuousLayout(true);
        splitViajesCastigos.setOneTouchExpandable(true);
        splitViajesCastigos.setBorder(null);

        JTabbedPane tabsDerecha = new JTabbedPane();
        tabsDerecha.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 12));
        tabsDerecha.addTab("Viajes, Castigos y Apelaciones", splitViajesCastigos);
        tabsDerecha.addTab("Planta: Colas FIFO, Prioridad y Cisternas LIFO", panelPlanta);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, tabsDerecha);
        splitPrincipal.setResizeWeight(0.25);
        splitPrincipal.setContinuousLayout(true);
        splitPrincipal.setOneTouchExpandable(true);
        splitPrincipal.setBorder(null);

        add(splitPrincipal, BorderLayout.CENTER);
        refrescar(sys);
    }

    // ==================== 1. PANEL IZQUIERDO: EMPLEADOS ====================

    private JPanel crearPanelEmpleados() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("Empleados y Cadena de Mando"));
        p.setMinimumSize(new Dimension(250, 300));

        arbolEmpUI.setFont(TemaYPFB.FUENTE_NORMAL);
        arbolEmpUI.setRowHeight(22);
        arbolEmpUI.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel,
                                                          boolean expanded, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                Object obj = ((DefaultMutableTreeNode) value).getUserObject();
                if (obj instanceof Conductor) {
                    Conductor c = (Conductor) obj;
                    setText(c.getId() + " - " + c.getNombre() + " [" + c.getDesempeno() + "/100]");
                    if (!sel) setForeground(c.getDesempeno() < 75 ? TemaYPFB.ROJO_ALERTA : TemaYPFB.AZUL_OSCURO);
                } else if (obj instanceof Supervisor) {
                    Supervisor s = (Supervisor) obj;
                    setText("[SUP] " + s.getId() + " - " + s.getNombre());
                    if (!sel) setForeground(TemaYPFB.AZUL_MEDIO);
                } else if (obj instanceof Gerente) {
                    Gerente g = (Gerente) obj;
                    setText("[GER] " + g.getId() + " - " + g.getNombre());
                    if (!sel) setForeground(new Color(146, 64, 14));
                }
                return this;
            }
        });
        arbolEmpUI.addTreeSelectionListener(e -> alSeleccionarEmpleadoEnArbol());

        txtFichaEmp.setEditable(false);
        txtFichaEmp.setFont(new Font(TemaYPFB.FUENTE_MONO.getFamily(), Font.PLAIN, 11));
        txtFichaEmp.setLineWrap(true);
        txtFichaEmp.setWrapStyleWord(true);
        txtFichaEmp.setBackground(TemaYPFB.CONSOLA_FONDO);
        txtFichaEmp.setForeground(TemaYPFB.CONSOLA_TEXTO);
        txtFichaEmp.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollFicha = new JScrollPane(txtFichaEmp);
        scrollFicha.setBorder(BorderFactory.createLineBorder(TemaYPFB.CONSOLA_BORDE, 1));
        TemaYPFB.estilizarScrollOscuro(scrollFicha);

        JSplitPane splitEmp = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(arbolEmpUI), scrollFicha);
        splitEmp.setResizeWeight(0.62);
        splitEmp.setContinuousLayout(true);
        splitEmp.setBorder(null);

        JPanel barraEmp = new JPanel(new GridLayout(1, 2, 5, 0));
        barraEmp.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnNuevoCond = TemaYPFB.crearBoton("+ Conductor", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnVerArbolCas = TemaYPFB.crearBoton("Arbol Castigos", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        btnNuevoCond.addActionListener(e -> dialogoNuevoConductor());
        btnVerArbolCas.addActionListener(e -> mostrarDialogoArbolCastigos());
        barraEmp.add(btnNuevoCond);
        barraEmp.add(btnVerArbolCas);

        p.add(splitEmp, BorderLayout.CENTER);
        p.add(barraEmp, BorderLayout.SOUTH);
        return p;
    }

    private void alSeleccionarEmpleadoEnArbol() {
        DefaultMutableTreeNode sel = (DefaultMutableTreeNode) arbolEmpUI.getLastSelectedPathComponent();
        if (sel == null || !(sel.getUserObject() instanceof UsuarioSistema)) return;
        UsuarioSistema u = (UsuarioSistema) sel.getUserObject();
        empleadoSeleccionadoId = u.getId();
        actualizarFichaEmpleado(u, true);

        if (chkFiltrarEmp.isSelected()) {
            refrescarTablas();
        }
    }

    private void actualizarFichaEmpleado(UsuarioSistema u, boolean sincronizarCombos) {
        if (u == null) {
            txtFichaEmp.setText("Haga clic en cualquier empleado del arbol para ver su desempeno, cadena de mando y seleccionarlo en los formularios.");
            return;
        }
        UsuarioSistema jefeInm = sys.arbolEmpleados().buscarJefeInmediato(u.getId());
        UsuarioSistema jefeSup = sys.arbolEmpleados().buscarJefeSuperior(u.getId());

        StringBuilder sb = new StringBuilder();
        sb.append("▸ ").append(u.getId()).append("  |  ").append(u.getRol()).append("\n");
        sb.append("  ").append(u.getNombre()).append("\n");
        sb.append("──────────────────────────────\n");
        if (u instanceof Conductor) {
            Conductor c = (Conductor) u;
            sb.append("Licencia : ").append(c.getLicencia()).append(" | Placa: ").append(c.getPlaca()).append("\n");
            sb.append("Desempeno: ").append(c.getDesempeno()).append("/100 (").append(c.nivel()).append(")\n");
            sb.append("Viajes   : ").append(c.getTotalViajes()).append(" | Incid.: ").append(c.getIncidencias())
              .append(" | Racha: ").append(c.getRacha()).append("\n");
            if (sincronizarCombos) {
                seleccionarConductorEnCombos(c.getId());
            }
        } else if (u instanceof Supervisor) {
            sb.append("Area     : ").append(((Supervisor) u).getArea()).append("\n");
        } else if (u instanceof Gerente) {
            sb.append("Depto    : ").append(((Gerente) u).getDepartamento()).append("\n");
        }
        sb.append("Jefe inm.: ").append(jefeInm != null ? jefeInm.getId() + " " + jefeInm.getNombre() : "(Raiz)").append("\n");
        sb.append("Superior : ").append(jefeSup != null ? jefeSup.getId() + " " + jefeSup.getNombre() : "(Raiz)");
        txtFichaEmp.setText(sb.toString());
        txtFichaEmp.setCaretPosition(0);
    }

    private void seleccionarConductorEnCombos(String condId) {
        seleccionarPorPrefijo(cbCondViaje, condId);
        seleccionarPorPrefijo(cbCondCastigo, condId);
        actualizarJefeRecomendadoParaCastigo();
    }

    private void seleccionarPorPrefijo(JComboBox<String> cb, String id) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).startsWith(id + " - ")) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    // ==================== 2. PANEL SUPERIOR DERECHO: VIAJE + ASIGNAR CASTIGO ====================

    private JPanel crearPanelViajeYCastigo() {
        // Evitar que cadenas largas en los combos ensanchen los formularios
        cbCondViaje.setPrototypeDisplayValue("C001 - Juan Perez");
        cbOrigen.setPrototypeDisplayValue("Valle Hermoso");
        cbDestino.setPrototypeDisplayValue("Puerto Suarez");
        cbCondCastigo.setPrototypeDisplayValue("C001 - Juan Perez");
        cbJefeCastigo.setPrototypeDisplayValue("G002 - Ana Quispe");

        JPanel contenedor = new JPanel(new GridLayout(1, 2, 8, 0));
        contenedor.setBackground(TemaYPFB.FONDO_CLARO);
        contenedor.add(crearTarjetaViaje());
        contenedor.add(crearTarjetaAsignarCastigo());
        return contenedor;
    }

    private JPanel crearTarjetaViaje() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("1. Registrar Viaje (Evaluacion Automatica)"));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(TemaYPFB.PANEL_BLANCO);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; grid.add(new JLabel("Viaje:"), c);
        c.gridx = 1; c.weightx = 0.4; grid.add(txtIdViaje, c);
        c.gridx = 2; c.weightx = 0; grid.add(new JLabel("Cond.:"), c);
        c.gridx = 3; c.weightx = 0.6; grid.add(cbCondViaje, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; grid.add(new JLabel("Origen:"), c);
        c.gridx = 1; c.weightx = 0.5; grid.add(cbOrigen, c);
        c.gridx = 2; c.weightx = 0; grid.add(new JLabel("Destino:"), c);
        c.gridx = 3; c.weightx = 0.5; grid.add(cbDestino, c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0; grid.add(new JLabel("Km real:"), c);
        c.gridx = 1; c.weightx = 0.5; grid.add(txtKm, c);
        c.gridx = 2; c.weightx = 0; grid.add(new JLabel("Horas:"), c);
        c.gridx = 3; c.weightx = 0.5; grid.add(txtHoras, c);

        c.gridx = 0; c.gridy = 3; c.weightx = 0; grid.add(new JLabel("Litros:"), c);
        c.gridx = 1; c.weightx = 0.5; grid.add(txtLitros, c);
        chkCompletado.setBackground(TemaYPFB.PANEL_BLANCO);
        c.gridx = 2; c.gridwidth = 2; c.weightx = 0.5; grid.add(chkCompletado, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 4; c.weightx = 0; grid.add(new JLabel("Obs.:"), c);
        c.gridx = 1; c.gridwidth = 3; c.weightx = 1.0; grid.add(txtObsViaje, c);

        lblPlanInfo.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblPlanInfo.setForeground(TemaYPFB.TEXTO_SUAVE);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 4;
        grid.add(lblPlanInfo, c);

        JPanel acciones = new JPanel(new GridLayout(1, 2, 6, 0));
        acciones.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnOptimo = TemaYPFB.crearBoton("Optimo A*", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnRegViaje = TemaYPFB.crearBoton("Registrar Viaje", TemaYPFB.VERDE_OK, Color.WHITE);
        btnOptimo.addActionListener(e -> cargarValoresOptimos());
        btnRegViaje.addActionListener(e -> registrarViaje());
        acciones.add(btnOptimo);
        acciones.add(btnRegViaje);

        p.add(grid, BorderLayout.CENTER);
        p.add(acciones, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTarjetaAsignarCastigo() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("2. Asignar Castigo (Menu Arbol de Castigos)"));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(TemaYPFB.PANEL_BLANCO);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; grid.add(new JLabel("Conductor:"), c);
        c.gridx = 1; c.weightx = 0.55; grid.add(cbCondCastigo, c);
        c.gridx = 2; c.weightx = 0; grid.add(new JLabel("Tipo:"), c);
        c.gridx = 3; c.weightx = 0.45; grid.add(cbTipoInc, c);

        cbCondCastigo.addActionListener(e -> actualizarJefeRecomendadoParaCastigo());

        // Boton que despliega el JPopupMenu jerarquico construido desde ArbolCastigos
        btnMenuCastigos.addActionListener(e -> {
            JPopupMenu menu = construirMenuArbolCastigos();
            menu.show(btnMenuCastigos, 0, btnMenuCastigos.getHeight());
        });
        c.gridx = 0; c.gridy = 1; c.gridwidth = 4; c.weightx = 1.0;
        grid.add(btnMenuCastigos, c);

        // Etiqueta visual del castigo elegido
        lblCastigoElegido.setOpaque(true);
        lblCastigoElegido.setBackground(new Color(241, 245, 249));
        lblCastigoElegido.setForeground(TemaYPFB.TEXTO_SUAVE);
        lblCastigoElegido.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCastigoElegido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaYPFB.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        c.gridx = 0; c.gridy = 2; c.gridwidth = 4;
        grid.add(lblCastigoElegido, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 3; c.weightx = 0; grid.add(new JLabel("Motivo:"), c);
        c.gridx = 1; c.gridwidth = 3; c.weightx = 1.0; grid.add(txtMotivoCastigo, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 4; c.weightx = 0; grid.add(new JLabel("Autoriza:"), c);
        c.gridx = 1; c.gridwidth = 2; c.weightx = 0.7; grid.add(cbJefeCastigo, c);
        chkAplicarYa.setBackground(TemaYPFB.PANEL_BLANCO);
        c.gridx = 3; c.gridwidth = 1; c.weightx = 0.3; grid.add(chkAplicarYa, c);

        JButton btnAsignar = TemaYPFB.crearBoton("Asignar Castigo al Conductor", TemaYPFB.ROJO_ALERTA, Color.WHITE);
        btnAsignar.addActionListener(e -> asignarCastigoDirecto());

        p.add(grid, BorderLayout.CENTER);
        p.add(btnAsignar, BorderLayout.SOUTH);
        return p;
    }

    /** Construye dinamicamente el menu en cascada recorriendo el ArbolCastigos (VerticeN + ListaSimple). */
    private JPopupMenu construirMenuArbolCastigos() {
        JPopupMenu popup = new JPopupMenu();
        VerticeN raiz = sys.arbolCastigos().getP();
        if (raiz == null) {
            popup.add(new JMenuItem("(Arbol de castigos vacio)"));
            return popup;
        }
        for (Nodo h = raiz.getHijos().getP(); h != null; h = h.getSig()) {
            VerticeN hijo = (VerticeN) h.getDato();
            popup.add(construirItemMenuArbol(hijo));
        }
        return popup;
    }

    private JMenuItem construirItemMenuArbol(VerticeN v) {
        if (v.getDato() instanceof Castigo) {
            Castigo cas = (Castigo) v.getDato();
            String etiqueta = String.format("[%s] %s  (-%d pts | %s)",
                    cas.getCodigo(), cas.getNombre(), cas.getPuntosDescuento(),
                    cas.esDemasiadoGrave() ? "ESCALA A GERENCIA" : "Jefe Inmediato");
            JMenuItem item = new JMenuItem(etiqueta);
            item.setFont(new Font("SansSerif", cas.esDemasiadoGrave() ? Font.BOLD : Font.PLAIN, 12));
            if (cas.getGravedad() == Gravedad.CRITICA) item.setForeground(TemaYPFB.ROJO_ALERTA);
            else if (cas.getGravedad() == Gravedad.GRAVE) item.setForeground(TemaYPFB.NARANJA_AVISO);
            item.addActionListener(e -> seleccionarCastigoDelMenu(cas));
            return item;
        }
        JMenu submenu = new JMenu(String.valueOf(v.getDato()));
        submenu.setFont(new Font("SansSerif", Font.BOLD, 12));
        for (Nodo h = v.getHijos().getP(); h != null; h = h.getSig()) {
            submenu.add(construirItemMenuArbol((VerticeN) h.getDato()));
        }
        return submenu;
    }

    private void seleccionarCastigoDelMenu(Castigo cas) {
        this.castigoSeleccionado = cas;
        lblCastigoElegido.setText(String.format("[%s] %s | %s (-%d pts) | %s",
                cas.getCodigo(), cas.getNombre(), cas.getGravedad(), cas.getPuntosDescuento(),
                cas.esDemasiadoGrave() ? "Requiere Gerencia" : "Jefe Inmediato"));

        if (cas.getGravedad() == Gravedad.CRITICA || cas.getGravedad() == Gravedad.GRAVE) {
            lblCastigoElegido.setBackground(new Color(254, 226, 226));
            lblCastigoElegido.setForeground(TemaYPFB.ROJO_ALERTA);
        } else if (cas.getGravedad() == Gravedad.MODERADA) {
            lblCastigoElegido.setBackground(new Color(254, 243, 199));
            lblCastigoElegido.setForeground(new Color(146, 64, 14));
        } else {
            lblCastigoElegido.setBackground(new Color(220, 252, 231));
            lblCastigoElegido.setForeground(TemaYPFB.VERDE_OK.darker());
        }

        if (txtMotivoCastigo.getText().trim().isEmpty()) {
            txtMotivoCastigo.setText(cas.getDescripcion());
        }
        actualizarJefeRecomendadoParaCastigo();
    }

    private void actualizarJefeRecomendadoParaCastigo() {
        String itemCond = (String) cbCondCastigo.getSelectedItem();
        if (itemCond == null) return;
        String condId = itemCond.split(" - ")[0].trim();

        UsuarioSistema sugerido;
        if (castigoSeleccionado != null && castigoSeleccionado.esDemasiadoGrave()) {
            sugerido = sys.arbolEmpleados().buscarJefeSuperior(condId);
        } else {
            sugerido = sys.arbolEmpleados().buscarJefeInmediato(condId);
        }
        if (sugerido != null) {
            seleccionarPorPrefijo(cbJefeCastigo, sugerido.getId());
        }
    }

    private void asignarCastigoDirecto() {
        String itemCond = (String) cbCondCastigo.getSelectedItem();
        if (itemCond == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un conductor.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (castigoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Despliegue el boton 'Seleccionar Castigo (Arbol)' y elija una sancion.",
                    "Castigo requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String condId = itemCond.split(" - ")[0].trim();
        TipoIncidencia tipo = (TipoIncidencia) cbTipoInc.getSelectedItem();
        String motivo = txtMotivoCastigo.getText().trim();
        String jefeItem = (String) cbJefeCastigo.getSelectedItem();
        String jefeId = jefeItem != null ? jefeItem.split(" - ")[0].trim() : null;
        boolean aplicarYa = chkAplicarYa.isSelected();

        final Penalizacion[] res = new Penalizacion[1];
        String salida = TemaYPFB.capturarSalida(() ->
                res[0] = sys.servicios().asignarCastigoManual(condId, txtIdViaje.getText().trim(),
                        tipo, castigoSeleccionado, motivo, aplicarYa, jefeId));

        onCambio.run();
        if (res[0] == null) {
            JOptionPane.showMessageDialog(this, "No se pudo asignar el castigo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Penalizacion p = res[0];
        String info = "Penalizacion registrada: " + p.getId()
                + "\nConductor: " + condId
                + "\nCastigo: " + p.getCastigoAsignado().getNombre() + " (-" + p.getPuntos() + " pts)"
                + "\nEstado actual: " + p.getEstado();
        if (aplicarYa && p.getEstado() != EstadoPenalizacion.APROBADA && !salida.isBlank()) {
            info += "\n\nNota de jerarquia:\n" + salida.trim()
                    + "\nLa penalizacion quedo PROPUESTA para que Gerencia la implemente abajo.";
        }
        JOptionPane.showMessageDialog(this, info, "Castigo Asignado",
                p.getEstado() == EstadoPenalizacion.APROBADA ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    // ==================== 3. PANEL INFERIOR DERECHO: PENALIZACIONES Y APELACIONES ====================

    private JPanel crearPanelPenalizacionesYApelaciones() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("3. Penalizaciones, Justificaciones y Apelaciones"));
        p.setMinimumSize(new Dimension(480, 180));

        JPanel barraTop = new JPanel(new BorderLayout());
        barraTop.setBackground(TemaYPFB.PANEL_BLANCO);
        chkFiltrarEmp.setBackground(TemaYPFB.PANEL_BLANCO);
        chkFiltrarEmp.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chkFiltrarEmp.addActionListener(e -> refrescarTablas());
        JLabel lblGuia = new JLabel("Seleccione una fila para Implementar, Justificar/Liberar, Apelar o Resolver:");
        lblGuia.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblGuia.setForeground(TemaYPFB.TEXTO_SUAVE);
        barraTop.add(lblGuia, BorderLayout.WEST);
        barraTop.add(chkFiltrarEmp, BorderLayout.EAST);

        // Sub-pestana 1: Penalizaciones + barra de acciones directas
        JPanel pPen = new JPanel(new BorderLayout(4, 4));
        pPen.setBackground(TemaYPFB.PANEL_BLANCO);
        pPen.add(new JScrollPane(tablaPen), BorderLayout.CENTER);

        JPanel barraPen = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        barraPen.setBackground(TemaYPFB.PANEL_BLANCO);
        btnImplementar.addActionListener(e -> accionImplementar());
        btnLiberar.addActionListener(e -> accionLiberar());
        btnApelar.addActionListener(e -> accionPresentarApelacion());
        btnResolverApe.addActionListener(e -> accionResolverApelacionDesdePenalizacion());
        btnMerito.addActionListener(e -> accionCondonarPorMerito());

        barraPen.add(btnImplementar);
        barraPen.add(btnLiberar);
        barraPen.add(btnApelar);
        barraPen.add(btnResolverApe);
        barraPen.add(btnMerito);
        pPen.add(barraPen, BorderLayout.SOUTH);

        // Sub-pestana 2: Apelaciones
        JPanel pApe = new JPanel(new BorderLayout(4, 4));
        pApe.setBackground(TemaYPFB.PANEL_BLANCO);
        pApe.add(new JScrollPane(tablaApe), BorderLayout.CENTER);
        JPanel barraApe = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        barraApe.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnAcepApe = TemaYPFB.crearBoton("Aceptar Apelacion (Liberar Castigo)", TemaYPFB.VERDE_OK, Color.WHITE);
        JButton btnRechApe = TemaYPFB.crearBoton("Rechazar Apelacion", TemaYPFB.ROJO_ALERTA, Color.WHITE);
        btnAcepApe.addActionListener(e -> resolverApelacionPorId(obtenerIdSeleccionado(tablaApe), true));
        btnRechApe.addActionListener(e -> resolverApelacionPorId(obtenerIdSeleccionado(tablaApe), false));
        barraApe.add(btnAcepApe);
        barraApe.add(btnRechApe);
        pApe.add(barraApe, BorderLayout.SOUTH);

        // Sub-pestana 3: Incidencias
        JPanel pInc = new JPanel(new BorderLayout(4, 4));
        pInc.setBackground(TemaYPFB.PANEL_BLANCO);
        pInc.add(new JScrollPane(tablaInc), BorderLayout.CENTER);

        subTabs.setFont(new Font("SansSerif", Font.BOLD, 11));
        subTabs.addTab("Penalizaciones", pPen);
        subTabs.addTab("Apelaciones", pApe);
        subTabs.addTab("Incidencias", pInc);

        p.add(barraTop, BorderLayout.NORTH);
        p.add(subTabs, BorderLayout.CENTER);
        return p;
    }

    private void instalarRendererEstadoPenalizacion() {
        tablaPen.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                if (!isSelected && value != null) {
                    String st = value.toString();
                    switch (st) {
                        case "APROBADA":
                            lbl.setBackground(new Color(254, 226, 226));
                            lbl.setForeground(TemaYPFB.ROJO_ALERTA);
                            break;
                        case "PROPUESTA":
                            lbl.setBackground(new Color(254, 243, 199));
                            lbl.setForeground(new Color(146, 64, 14));
                            break;
                        case "APELADA":
                            lbl.setBackground(new Color(237, 233, 254));
                            lbl.setForeground(TemaYPFB.MORADO_TRAZO);
                            break;
                        case "ANULADA":
                            lbl.setBackground(new Color(220, 252, 231));
                            lbl.setForeground(TemaYPFB.VERDE_OK.darker());
                            break;
                        case "SUSPENDIDA":
                            lbl.setBackground(new Color(219, 234, 254));
                            lbl.setForeground(TemaYPFB.AZUL_MEDIO);
                            break;
                        default:
                            lbl.setBackground(Color.WHITE);
                            lbl.setForeground(TemaYPFB.TEXTO_SUAVE);
                    }
                }
                return lbl;
            }
        });
    }

    private void actualizarEstadoBotonesPenalizacion() {
        String idP = obtenerIdSeleccionado(tablaPen);
        Penalizacion p = idP != null ? sys.servicios().buscarPenalizacion(idP) : null;
        if (p == null) {
            btnImplementar.setEnabled(true);
            btnLiberar.setEnabled(true);
            btnApelar.setEnabled(true);
            btnResolverApe.setEnabled(true);
            btnMerito.setEnabled(true);
            return;
        }
        EstadoPenalizacion st = p.getEstado();
        boolean abierta = (st != EstadoPenalizacion.ANULADA
                && st != EstadoPenalizacion.CERRADA
                && st != EstadoPenalizacion.RECHAZADA);
        btnImplementar.setEnabled(st == EstadoPenalizacion.PROPUESTA || st == EstadoPenalizacion.SUSPENDIDA);
        btnLiberar.setEnabled(abierta);
        btnApelar.setEnabled(st == EstadoPenalizacion.APROBADA);
        btnResolverApe.setEnabled(st == EstadoPenalizacion.APELADA);
        btnMerito.setEnabled(abierta && p.getIncidencia().getGravedad() == Gravedad.LEVE);
    }

    // ==================== ACCIONES DE VIAJES, PENALIZACIONES Y APELACIONES ====================

    private void cargarValoresOptimos() {
        String ori = (String) cbOrigen.getSelectedItem();
        String des = (String) cbDestino.getSelectedItem();
        if (ori == null || des == null) return;
        ResultadoRuta plan = sys.mapa().getGrafo().buscarRuta(ori, des, Grafo.DISTANCIA, true);
        if (plan == null || plan.getRuta() == null) {
            lblPlanInfo.setText("Sin ruta habilitada entre " + ori + " y " + des);
            lblPlanInfo.setForeground(TemaYPFB.ROJO_ALERTA);
            return;
        }
        txtKm.setText(String.format("%.1f", plan.getDistanciaKm()).replace(',', '.'));
        txtHoras.setText(String.format("%.2f", plan.getTiempoHoras()).replace(',', '.'));
        lblPlanInfo.setText(String.format("Optimo A*: %.1f km | %.2f h | Bs %.0f",
                plan.getDistanciaKm(), plan.getTiempoHoras(), plan.getCostoBs()));
        lblPlanInfo.setForeground(TemaYPFB.VERDE_OK);
    }

    private void registrarViaje() {
        String idViaje = txtIdViaje.getText().trim();
        String itemCond = (String) cbCondViaje.getSelectedItem();
        String ori = (String) cbOrigen.getSelectedItem();
        String des = (String) cbDestino.getSelectedItem();
        if (idViaje.isEmpty() || itemCond == null || ori == null || des == null) {
            JOptionPane.showMessageDialog(this, "Complete ID viaje, conductor, origen y destino.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ori.equalsIgnoreCase(des)) {
            JOptionPane.showMessageDialog(this, "El origen y el destino deben ser diferentes.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idCond = itemCond.split(" - ")[0].trim();
        double litros, km, horas;
        try {
            litros = Double.parseDouble(txtLitros.getText().trim().replace(',', '.'));
            km = Double.parseDouble(txtKm.getText().trim().replace(',', '.'));
            horas = Double.parseDouble(txtHoras.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Litros, km y horas deben ser numeros validos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (litros < 0 || km < 0 || horas < 0) {
            JOptionPane.showMessageDialog(this, "Litros, km y horas no pueden ser negativos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final Incidencia[] res = new Incidencia[1];
        String consola = TemaYPFB.capturarSalida(() ->
                res[0] = sys.servicios().registrarViajeDesdeMapa(idViaje, idCond, ori, des,
                        litros, km, horas, chkCompletado.isSelected(), txtObsViaje.getText().trim()));

        txtIdViaje.setText(sys.servicios().siguienteIdViaje());
        txtObsViaje.setText("");
        onCambio.run();

        if (res[0] == null) {
            JOptionPane.showMessageDialog(this,
                    consola.isBlank() ? "Viaje cumplido correctamente (+2 desempeno)." : consola.trim(),
                    "Viaje Correcto", JOptionPane.INFORMATION_MESSAGE);
        } else {
            subTabs.setSelectedIndex(0);
            JOptionPane.showMessageDialog(this,
                    "Se detecto incidencia y se propuso penalizacion en la tabla inferior:\n" + res[0],
                    "Incidencia Detectada", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JComboBox<String> comboJefesRecomendados(Penalizacion p) {
        JComboBox<String> cb = new JComboBox<>();
        UsuarioSistema recomendado = null;
        if (p != null && p.getIncidencia() != null) {
            String condId = p.getIncidencia().getConductorId();
            boolean grave = p.getCastigoAsignado() != null && p.getCastigoAsignado().esDemasiadoGrave();
            recomendado = grave
                    ? sys.arbolEmpleados().buscarJefeSuperior(condId)
                    : sys.arbolEmpleados().buscarJefeInmediato(condId);
        }

        int idxSel = 0;
        int i = 0;
        ListaDoble jefes = sys.arbolEmpleados().obtenerJefes();
        for (NodoD q = jefes.getP(); q != null; q = q.getSig()) {
            UsuarioSistema u = (UsuarioSistema) q.getDato();
            String tag = (recomendado != null && u.getId().equalsIgnoreCase(recomendado.getId())) ? " [RECOMENDADO]" : "";
            cb.addItem(u.getId() + " - " + u.getNombre() + " (" + u.getRol() + ")" + tag);
            if (!tag.isEmpty()) idxSel = i;
            i++;
        }
        if (cb.getItemCount() > 0) cb.setSelectedIndex(idxSel);
        return cb;
    }

    private String extraerIdCombo(JComboBox<String> cb) {
        Object sel = cb.getSelectedItem();
        if (sel == null) return "";
        return String.valueOf(sel).split(" - ")[0].trim();
    }

    private void accionImplementar() {
        String idP = obtenerIdSeleccionado(tablaPen);
        Penalizacion p = idP != null ? sys.servicios().buscarPenalizacion(idP) : null;
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una penalizacion PROPUESTA o SUSPENDIDA.", "Seleccion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<String> cbJefe = comboJefesRecomendados(p);
        JTextField txtObs = new JTextField("Confirmado segun cadena de mando");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Penalizacion:")); form.add(new JLabel(idP + " (" + p.getCastigoAsignado().getNombre() + ")"));
        form.add(new JLabel("Jefe Autorizador:")); form.add(cbJefe);
        form.add(new JLabel("Observacion:")); form.add(txtObs);

        if (JOptionPane.showConfirmDialog(this, form, "Implementar Castigo", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String jefeId = extraerIdCombo(cbJefe);
        if (jefeId.isEmpty()) return;
        final boolean[] ok = new boolean[1];
        String msg = TemaYPFB.capturarSalida(() -> {
            try {
                ok[0] = sys.servicios().implementarCastigo(idP, jefeId, txtObs.getText().trim());
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        });
        onCambio.run();
        JOptionPane.showMessageDialog(this,
                ok[0] ? "Castigo implementado por " + jefeId + ". Desempeno actualizado."
                      : "No se pudo implementar.\n" + msg.trim(),
                "Implementar Castigo", ok[0] ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void accionLiberar() {
        String idP = obtenerIdSeleccionado(tablaPen);
        Penalizacion p = idP != null ? sys.servicios().buscarPenalizacion(idP) : null;
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una penalizacion en la tabla.", "Seleccion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<String> cbJefe = comboJefesRecomendados(p);
        JTextField txtMot = new JTextField("Bloqueo vial / emergencia comprobada");
        JTextField txtEv = new JTextField("ACTA-RESPALDO-01");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Penalizacion:")); form.add(new JLabel(idP));
        form.add(new JLabel("Autorizador:")); form.add(cbJefe);
        form.add(new JLabel("Motivo:")); form.add(txtMot);
        form.add(new JLabel("Evidencia:")); form.add(txtEv);

        if (JOptionPane.showConfirmDialog(this, form, "Justificar y Liberar Castigo", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String jefeId = extraerIdCombo(cbJefe);
        if (jefeId.isEmpty()) return;
        final boolean[] ok = new boolean[1];
        String msg = TemaYPFB.capturarSalida(() ->
                ok[0] = sys.servicios().liberarCastigoPorJustificacion(idP, jefeId, txtMot.getText().trim(), txtEv.getText().trim()));
        onCambio.run();
        JOptionPane.showMessageDialog(this,
                ok[0] ? "Conductor liberado del castigo y puntos restituidos."
                      : "No se pudo liberar.\n" + msg.trim(),
                "Liberar Castigo", ok[0] ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void accionPresentarApelacion() {
        String idP = obtenerIdSeleccionado(tablaPen);
        Penalizacion p = idP != null ? sys.servicios().buscarPenalizacion(idP) : null;
        if (p == null || p.getEstado() != EstadoPenalizacion.APROBADA) {
            JOptionPane.showMessageDialog(this, "Seleccione una penalizacion en estado APROBADA para apelar.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JTextField txtMotivo = new JTextField("Falla mecanica / bloqueo en carretera");
        JTextField txtEv = new JTextField("EVIDENCIA-GPS-01");
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Penalizacion:")); form.add(new JLabel(idP));
        form.add(new JLabel("Conductor:")); form.add(new JLabel(p.getIncidencia().getConductorId()));
        form.add(new JLabel("Motivo apelacion:")); form.add(txtMotivo);
        form.add(new JLabel("Evidencia:")); form.add(txtEv);

        if (JOptionPane.showConfirmDialog(this, form, "Presentar Apelacion", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        Apelacion a = sys.servicios().presentarApelacion(idP, p.getIncidencia().getConductorId(),
                txtMotivo.getText().trim(), txtEv.getText().trim());
        onCambio.run();
        JOptionPane.showMessageDialog(this,
                a != null ? "Apelacion " + a.getId() + " presentada. Ahora puede resolverla con 'Resolver Apelacion'."
                          : "No se pudo presentar la apelacion.",
                "Apelacion", a != null ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void accionResolverApelacionDesdePenalizacion() {
        String idP = obtenerIdSeleccionado(tablaPen);
        if (idP == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una penalizacion en estado APELADA.", "Seleccion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Apelacion a = sys.servicios().buscarApelacionPendientePorPenalizacion(idP);
        if (a == null) {
            JOptionPane.showMessageDialog(this, "La penalizacion " + idP + " no tiene una apelacion pendiente.",
                    "Sin apelacion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Penalizacion p = sys.servicios().buscarPenalizacion(idP);
        JComboBox<String> cbJefe = comboJefesRecomendados(p);
        JComboBox<String> cbDecision = new JComboBox<>(new String[]{"ACEPTAR (Anular castigo y devolver puntos)", "RECHAZAR (Cerrar penalizacion)"});
        JTextField txtResp = new JTextField("Revision completada segun evidencia presentada");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Apelacion:")); form.add(new JLabel(a.getId() + " | Motivo: " + a.getMotivo()));
        form.add(new JLabel("Evidencia:")); form.add(new JLabel(a.getEvidencia()));
        form.add(new JLabel("Decision:")); form.add(cbDecision);
        form.add(new JLabel("Revisor:")); form.add(cbJefe);
        form.add(new JLabel("Respuesta:")); form.add(txtResp);

        if (JOptionPane.showConfirmDialog(this, form, "Resolver Apelacion " + a.getId(), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        boolean aceptar = cbDecision.getSelectedIndex() == 0;
        String revisorId = extraerIdCombo(cbJefe);
        if (revisorId.isEmpty()) return;
        ejecutarResolucionApelacion(a.getId(), aceptar, revisorId, txtResp.getText().trim());
    }

    private void resolverApelacionPorId(String idA, boolean aceptar) {
        if (idA == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una apelacion PENDIENTE.", "Seleccion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Apelacion a = sys.servicios().buscarApelacion(idA);
        if (a == null) return;
        if (!"PENDIENTE".equals(a.getEstado())) {
            JOptionPane.showMessageDialog(this, "La apelacion " + idA + " ya fue resuelta (" + a.getEstado() + ").",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Penalizacion p = sys.servicios().buscarPenalizacion(a.getPenalizacionId());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No se encontro la penalizacion asociada.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JComboBox<String> cbJefe = comboJefesRecomendados(p);
        JTextField txtResp = new JTextField(aceptar ? "Evidencia validada, castigo liberado" : "Evidencia insuficiente");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Apelacion:")); form.add(new JLabel(idA));
        form.add(new JLabel("Revisor:")); form.add(cbJefe);
        form.add(new JLabel("Respuesta:")); form.add(txtResp);

        if (JOptionPane.showConfirmDialog(this, form, aceptar ? "Aceptar Apelacion" : "Rechazar Apelacion",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String revisorId = extraerIdCombo(cbJefe);
        if (revisorId.isEmpty()) return;
        ejecutarResolucionApelacion(idA, aceptar, revisorId, txtResp.getText().trim());
    }

    private void ejecutarResolucionApelacion(String idA, boolean aceptar, String revisorId, String resp) {
        final boolean[] ok = new boolean[1];
        String msg = TemaYPFB.capturarSalida(() -> {
            try {
                ok[0] = sys.servicios().resolverApelacion(idA, aceptar, revisorId, resp);
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        });
        onCambio.run();
        JOptionPane.showMessageDialog(this,
                ok[0] ? (aceptar ? "Apelacion ACEPTADA: castigo anulado y puntos restituidos." : "Apelacion RECHAZADA: penalizacion cerrada.")
                      : "No se pudo resolver la apelacion.\n" + msg.trim(),
                "Resolucion de Apelacion", ok[0] ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void accionCondonarPorMerito() {
        String idP = obtenerIdSeleccionado(tablaPen);
        Penalizacion p = idP != null ? sys.servicios().buscarPenalizacion(idP) : null;
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una penalizacion LEVE.", "Seleccion", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<String> cbJefe = comboJefesRecomendados(p);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Penalizacion:")); form.add(new JLabel(idP));
        form.add(new JLabel("Autorizador:")); form.add(cbJefe);
        if (JOptionPane.showConfirmDialog(this, form, "Condonar Falta Leve por Merito (Racha >= 3)",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String jefeId = extraerIdCombo(cbJefe);
        if (jefeId.isEmpty()) return;
        boolean ok = sys.servicios().liberarCastigoLevePorMerito(idP, p.getIncidencia().getConductorId(), jefeId);
        onCambio.run();
        JOptionPane.showMessageDialog(this,
                ok ? "Falta leve condonada por merito." : "Requiere gravedad LEVE y racha >= 3 viajes correctos.",
                "Condonacion por Merito", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void dialogoNuevoConductor() {
        ListaDoble jefes = sys.arbolEmpleados().obtenerJefes();
        JComboBox<String> cbJefe = new JComboBox<>();
        for (NodoD q = jefes.getP(); q != null; q = q.getSig()) {
            UsuarioSistema u = (UsuarioSistema) q.getDato();
            cbJefe.addItem(u.getId() + " - " + u.getNombre() + " (" + u.getRol() + ")");
        }

        JTextField fId = new JTextField(String.format("C%03d", sys.servicios().getConductores().nroElem() + 1));
        JTextField fNombre = new JTextField();
        JTextField fTel = new JTextField("70000099");
        JTextField fCorreo = new JTextField("conductor@ypfb.bo");
        JTextField fLic = new JTextField("LP-9900");
        JTextField fPlaca = new JTextField("5500-YPF");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("ID Conductor:")); form.add(fId);
        form.add(new JLabel("Nombre completo:")); form.add(fNombre);
        form.add(new JLabel("Telefono:")); form.add(fTel);
        form.add(new JLabel("Correo:")); form.add(fCorreo);
        form.add(new JLabel("Licencia:")); form.add(fLic);
        form.add(new JLabel("Placa cisterna:")); form.add(fPlaca);
        form.add(new JLabel("Jefe Inmediato:")); form.add(cbJefe);

        if (JOptionPane.showConfirmDialog(this, form, "Registrar Nuevo Conductor", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String id = fId.getText().trim();
        String nombre = fNombre.getText().trim();
        if (id.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID y nombre son obligatorios.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Conductor nuevo = new Conductor(id, nombre, fTel.getText().trim(), fCorreo.getText().trim(),
                fLic.getText().trim(), fPlaca.getText().trim());
        String jefeId = extraerIdCombo(cbJefe);
        if (!sys.servicios().registrarConductorConJefe(nuevo, jefeId)) {
            JOptionPane.showMessageDialog(this, "No se pudo registrar el conductor (ID duplicado o jefe invalido).",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onCambio.run();
    }

    private void mostrarDialogoArbolCastigos() {
        JTree tree = new JTree(construirNodoSwing(sys.arbolCastigos().getP()));
        tree.setFont(TemaYPFB.FUENTE_NORMAL);
        for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i);
        JScrollPane sp = new JScrollPane(tree);
        sp.setPreferredSize(new Dimension(560, 340));
        JOptionPane.showMessageDialog(this, sp, "Estructura Completa del Arbol de Castigos (N-ario Unilateral)",
                JOptionPane.PLAIN_MESSAGE);
    }

    // ==================== UTILIDADES Y REFRESCO ====================

    private String obtenerIdSeleccionado(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return null;
        return String.valueOf(tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), 0));
    }

    private DefaultMutableTreeNode buscarNodoEmpleado(DefaultMutableTreeNode nodo, String idEmp) {
        if (nodo == null || idEmp == null) return null;
        if (nodo.getUserObject() instanceof UsuarioSistema) {
            UsuarioSistema u = (UsuarioSistema) nodo.getUserObject();
            if (u.getId().equalsIgnoreCase(idEmp)) return nodo;
        }
        for (int i = 0; i < nodo.getChildCount(); i++) {
            DefaultMutableTreeNode r = buscarNodoEmpleado((DefaultMutableTreeNode) nodo.getChildAt(i), idEmp);
            if (r != null) return r;
        }
        return null;
    }

    private DefaultMutableTreeNode construirNodoSwing(VerticeN v) {
        if (v == null) return new DefaultMutableTreeNode("(Vacio)");
        DefaultMutableTreeNode nodo = new DefaultMutableTreeNode(v.getDato());
        for (Nodo h = v.getHijos().getP(); h != null; h = h.getSig()) {
            nodo.add(construirNodoSwing((VerticeN) h.getDato()));
        }
        return nodo;
    }

    private void refrescarTablas() {
        String filtro = chkFiltrarEmp.isSelected() ? empleadoSeleccionadoId : null;

        modeloPen.setRowCount(0);
        for (NodoD n = sys.servicios().getPenalizaciones().getCabecera(); n != null; n = n.getSig()) {
            Penalizacion p = (Penalizacion) n.getDato();
            String condId = p.getIncidencia().getConductorId();
            if (filtro != null && !condId.equalsIgnoreCase(filtro)) continue;
            modeloPen.addRow(new Object[]{
                    p.getId(), condId,
                    p.getCastigoAsignado() != null ? p.getCastigoAsignado().getNombre() : "-",
                    p.getIncidencia().getGravedad(), p.getEstado(),
                    p.getJefeInmediatoId(),
                    p.getJefeEscaladoId().isBlank() ? "-" : p.getJefeEscaladoId(),
                    "-" + p.getPuntos() + " pts", p.getObservacion()
            });
        }

        int apePendientes = 0;
        modeloApe.setRowCount(0);
        for (NodoD n = sys.servicios().getApelaciones().getCabecera(); n != null; n = n.getSig()) {
            Apelacion a = (Apelacion) n.getDato();
            if ("PENDIENTE".equals(a.getEstado())) apePendientes++;
            if (filtro != null && !a.getConductorId().equalsIgnoreCase(filtro)) continue;
            modeloApe.addRow(new Object[]{
                    a.getId(), a.getPenalizacionId(), a.getConductorId(), a.getEstado(),
                    a.getMotivo(), a.getEvidencia(), a.getRevisor(), a.getRespuesta()
            });
        }

        modeloInc.setRowCount(0);
        for (NodoD n = sys.servicios().getIncidencias().getCabecera(); n != null; n = n.getSig()) {
            Incidencia i = (Incidencia) n.getDato();
            if (filtro != null && !i.getConductorId().equalsIgnoreCase(filtro)) continue;
            modeloInc.addRow(new Object[]{
                    i.getId(), i.getConductorId(), i.getViajeId(), i.getTipo(),
                    i.getGravedad(), i.getEstado(), i.getDescripcion(), i.getJustificacion()
            });
        }

        subTabs.setTitleAt(0, "Penalizaciones (" + modeloPen.getRowCount() + ")");
        subTabs.setTitleAt(1, "Apelaciones (" + apePendientes + " pend.)");
        subTabs.setTitleAt(2, "Incidencias (" + modeloInc.getRowCount() + ")");
        actualizarEstadoBotonesPenalizacion();
    }

    public void refrescar(SistemaYPFB sysActual) {
        this.sys = sysActual;
        txtIdViaje.setText(sys.servicios().siguienteIdViaje());

        // 1. Arbol de empleados (preservando seleccion y refrescando ficha)
        DefaultMutableTreeNode raizUI = construirNodoSwing(sys.arbolEmpleados().getP());
        arbolEmpUI.setModel(new DefaultTreeModel(raizUI));
        for (int i = 0; i < arbolEmpUI.getRowCount(); i++) arbolEmpUI.expandRow(i);
        if (empleadoSeleccionadoId != null) {
            DefaultMutableTreeNode nodoSel = buscarNodoEmpleado(raizUI, empleadoSeleccionadoId);
            if (nodoSel != null) {
                arbolEmpUI.setSelectionPath(new TreePath(nodoSel.getPath()));
                actualizarFichaEmpleado((UsuarioSistema) nodoSel.getUserObject(), false);
            } else {
                empleadoSeleccionadoId = null;
                actualizarFichaEmpleado(null, false);
            }
        } else {
            actualizarFichaEmpleado(null, false);
        }

        // 2. Combos de conductores
        String prevViaje = (String) cbCondViaje.getSelectedItem();
        String prevCas = (String) cbCondCastigo.getSelectedItem();
        cbCondViaje.removeAllItems();
        cbCondCastigo.removeAllItems();
        for (NodoD n = sys.servicios().getConductores().getCabecera(); n != null; n = n.getSig()) {
            Conductor c = (Conductor) n.getDato();
            String item = c.getId() + " - " + c.getNombre();
            cbCondViaje.addItem(item);
            cbCondCastigo.addItem(item);
        }
        if (prevViaje != null) cbCondViaje.setSelectedItem(prevViaje);
        if (prevCas != null) cbCondCastigo.setSelectedItem(prevCas);

        // 3. Combos de jefes (desde ArbolEmpleados.obtenerJefes)
        String prevJefe = (String) cbJefeCastigo.getSelectedItem();
        cbJefeCastigo.removeAllItems();
        ListaDoble jefes = sys.arbolEmpleados().obtenerJefes();
        for (NodoD q = jefes.getP(); q != null; q = q.getSig()) {
            UsuarioSistema u = (UsuarioSistema) q.getDato();
            cbJefeCastigo.addItem(u.getId() + " - " + u.getNombre());
        }
        if (prevJefe != null) cbJefeCastigo.setSelectedItem(prevJefe);
        actualizarJefeRecomendadoParaCastigo();

        // 4. Combos de origen/destino del mapa
        String prevOri = (String) cbOrigen.getSelectedItem();
        String prevDes = (String) cbDestino.getSelectedItem();
        cbOrigen.removeAllItems();
        cbDestino.removeAllItems();
        Grafo g = sys.mapa().getGrafo();
        for (int i = 0; i < g.nroVertices(); i++) {
            String nombre = g.getVertice(i).getNombre();
            cbOrigen.addItem(nombre);
            cbDestino.addItem(nombre);
        }
        if (prevOri != null) cbOrigen.setSelectedItem(prevOri); else cbOrigen.setSelectedItem("Senkata");
        if (prevDes != null) cbDestino.setSelectedItem(prevDes); else cbDestino.setSelectedItem("Oruro");

        // 5. Tablas y panel de planta
        refrescarTablas();
        if (panelPlanta != null) {
            panelPlanta.refrescar(sysActual);
        }
    }
}
