package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.Nodo;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.VerticeN;
import ypfb.grafo.Grafo;
import ypfb.grafo.VerticeG;
import ypfb.modelo.Cisterna;
import ypfb.modelo.CompartimentoCisterna;
import ypfb.modelo.Conductor;
import ypfb.modelo.OperacionHistorial;
import ypfb.modelo.PedidoDespacho;
import ypfb.modelo.TurnoPlanta;
import ypfb.modelo.UsuarioSistema;
import ypfb.servicio.SistemaYPFB;

/**
 * Panel grafico de Operaciones de Planta (Objetivos 5 y 6 / Seccion 1.7.4):
 *  - Cola FIFO de turnos de empleados y Cola FIFO de camiones cisterna en bahia.
 *  - Cola de Prioridad de despachos urgentes por bajo stock.
 *  - Pila LIFO de llenado y vaciado de compartimentos de cisternas.
 *  - Pila LIFO de historial de operaciones con boton de Deshacer (revertir).
 */
public class PanelPlantaOperaciones extends JPanel {
    private static final long serialVersionUID = 1L;

    private SistemaYPFB sys;
    private final Runnable onCambio;
    private boolean actualizandoCombos = false;

    // Controles Turnos y Cola Cisternas (FIFO)
    private final JComboBox<String> cbEmpleadoTurno = new JComboBox<>();
    private final JComboBox<String> cbPlantaTurno = new JComboBox<>();
    private final JTextField txtTareaTurno = new JTextField("Control de carga en bahia", 14);
    private final DefaultTableModel modeloTurnos;
    private final DefaultTableModel modeloColaCisternas;
    private final JComboBox<String> cbCisternaEncolar = new JComboBox<>();

    // Controles Cola de Prioridad (Despachos Urgentes)
    private final JComboBox<String> cbPlantaUrgente = new JComboBox<>();
    private final JComboBox<String> cbDestinoUrgente = new JComboBox<>();
    private final JTextField txtLitrosUrgente = new JTextField("4500", 6);
    private final DefaultTableModel modeloPrioridad;

    // Controles Cisternas y Compartimentos (Pila LIFO)
    private final JComboBox<String> cbCisternaActiva = new JComboBox<>();
    private final JComboBox<String> cbCombustible = new JComboBox<>(new String[]{
            "Gasolina Especial", "Diesel Oil", "Gasolina Premium"
    });
    private final JTextField txtLitrosComp = new JTextField("5000", 6);
    private final JComboBox<String> cbPlantaCarga = new JComboBox<>();
    private final JComboBox<String> cbDestinoCarga = new JComboBox<>();
    private final JProgressBar barraCapacidad = new JProgressBar(0, 100);
    private final JLabel lblEstadoCisterna = new JLabel("Seleccione una cisterna");
    private final DefaultTableModel modeloCompartimentos;

    // Controles Historial con Deshacer (Pila LIFO)
    private final DefaultTableModel modeloHistorial;
    private final JLabel lblUltimoResultado = new JLabel("Operaciones de planta listas.");

    public PanelPlantaOperaciones(SistemaYPFB sys, Runnable onCambio) {
        this.sys = sys;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        TemaYPFB.aplicarFondoClaro(this);

        modeloTurnos = crearModeloNoEditable(new String[]{"Orden FIFO", "ID Turno", "Empleado", "Rol", "Planta", "Tarea", "Hora"});
        modeloColaCisternas = crearModeloNoEditable(new String[]{"Orden FIFO", "Cisterna", "Placa", "Conductor", "Ubicacion", "Carga Actual"});
        modeloPrioridad = crearModeloNoEditable(new String[]{"Prioridad", "Pedido", "Planta Origen", "Destino Critico", "Litros", "% Stock"});
        modeloCompartimentos = crearModeloNoEditable(new String[]{"Posicion LIFO", "Comp #", "Combustible", "Litros", "Origen -> Destino"});
        modeloHistorial = crearModeloNoEditable(new String[]{"Posicion LIFO", "ID", "Hora", "Tipo", "Detalle de Operacion"});

        JPanel grilla = new JPanel(new GridLayout(2, 2, 8, 8));
        grilla.setOpaque(false);
        grilla.add(crearTarjetaColasFifo());
        grilla.add(crearTarjetaCompartimentosLifo());
        grilla.add(crearTarjetaColaPrioridad());
        grilla.add(crearTarjetaHistorialLifo());

        JPanel barraPie = new JPanel(new BorderLayout(8, 2));
        barraPie.setBackground(TemaYPFB.PANEL_BLANCO);
        barraPie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaYPFB.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        lblUltimoResultado.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 12));
        lblUltimoResultado.setForeground(TemaYPFB.AZUL_OSCURO);
        barraPie.add(lblUltimoResultado, BorderLayout.CENTER);

        add(grilla, BorderLayout.CENTER);
        add(barraPie, BorderLayout.SOUTH);
        refrescar(sys);
    }

    private DefaultTableModel crearModeloNoEditable(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ==================== 1. COLAS FIFO (TURNOS Y BAHIA DE CISTERNAS) ====================

    private JPanel crearTarjetaColasFifo() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("1. Colas FIFO: Turnos de Empleados y Espera de Cisternas"));

        JTabbedPane tabsFifo = new JTabbedPane();
        tabsFifo.setFont(new Font("SansSerif", Font.BOLD, 11));

        // Pestaña Turnos
        JPanel pTurnos = new JPanel(new BorderLayout(4, 4));
        pTurnos.setBackground(TemaYPFB.PANEL_BLANCO);
        JTable tTurnos = new JTable(modeloTurnos);
        TemaYPFB.estilizarTabla(tTurnos);
        pTurnos.add(new JScrollPane(tTurnos), BorderLayout.CENTER);

        JPanel ctrlTurnos = new JPanel(new GridBagLayout());
        ctrlTurnos.setBackground(TemaYPFB.PANEL_BLANCO);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.fill = GridBagConstraints.HORIZONTAL;
        cbEmpleadoTurno.setPrototypeDisplayValue("S001 - Luis Vargas");
        cbPlantaTurno.setPrototypeDisplayValue("Valle Hermoso");

        c.gridx = 0; c.gridy = 0; c.weightx = 0.45; ctrlTurnos.add(cbEmpleadoTurno, c);
        c.gridx = 1; c.weightx = 0.30; ctrlTurnos.add(cbPlantaTurno, c);
        c.gridx = 2; c.weightx = 0.25; ctrlTurnos.add(txtTareaTurno, c);

        JPanel botTurnos = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        botTurnos.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnEncTurno = TemaYPFB.crearBotonCompacto("Encolar Turno", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnDesTurno = TemaYPFB.crearBotonCompacto("Atender Primero (FIFO)", TemaYPFB.VERDE_OK, Color.WHITE);
        JButton btnVerTurno = TemaYPFB.crearBotonCompacto("Ver Frente", TemaYPFB.AZUL_OSCURO, Color.WHITE);

        btnEncTurno.addActionListener(e -> {
            String empId = extraerId(cbEmpleadoTurno);
            String planta = (String) cbPlantaTurno.getSelectedItem();
            TurnoPlanta t = sys.planta().encolarTurnoEmpleado(empId, planta, txtTareaTurno.getText().trim(), true);
            notificar(t != null ? "Turno encolado al final (FIFO): " + t.getIdTurno() + " (" + t.getNombreEmpleado() + ")"
                                : "No se pudo encolar el turno.");
        });
        btnDesTurno.addActionListener(e -> {
            TurnoPlanta t = sys.planta().atenderSiguienteTurno();
            notificar(t != null ? "Atendido del frente (FIFO): " + t.getIdTurno() + " — " + t.getNombreEmpleado()
                                : "La cola FIFO de turnos esta vacia.");
        });
        btnVerTurno.addActionListener(e -> {
            TurnoPlanta t = sys.planta().verPrimerTurno();
            mostrarEstado(t != null ? "Frente actual de turnos: " + t : "Cola de turnos vacia (tam=0).");
        });

        botTurnos.add(btnEncTurno);
        botTurnos.add(btnDesTurno);
        botTurnos.add(btnVerTurno);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 3;
        ctrlTurnos.add(botTurnos, c);
        pTurnos.add(ctrlTurnos, BorderLayout.SOUTH);

        // Pestaña Cola de Cisternas
        JPanel pColaCis = new JPanel(new BorderLayout(4, 4));
        pColaCis.setBackground(TemaYPFB.PANEL_BLANCO);
        JTable tColaCis = new JTable(modeloColaCisternas);
        TemaYPFB.estilizarTabla(tColaCis);
        pColaCis.add(new JScrollPane(tColaCis), BorderLayout.CENTER);

        JPanel botCis = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        botCis.setBackground(TemaYPFB.PANEL_BLANCO);
        cbCisternaEncolar.setPrototypeDisplayValue("CIS-01 - 2450-YPF");
        JButton btnEncCis = TemaYPFB.crearBotonCompacto("Encolar a Bahia", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnAtCis = TemaYPFB.crearBotonCompacto("Atender Primera (FIFO)", TemaYPFB.VERDE_OK, Color.WHITE);

        btnEncCis.addActionListener(e -> {
            String idCis = extraerId(cbCisternaEncolar);
            boolean ok = sys.planta().encolarCisternaCarga(idCis, true);
            notificar(ok ? "Cisterna " + idCis + " encolada para carga (FIFO)."
                         : "La cisterna " + idCis + " ya se encuentra en la cola.");
        });
        btnAtCis.addActionListener(e -> {
            Cisterna cis = sys.planta().atenderSiguienteCisternaCarga();
            if (cis != null) {
                seleccionarPorPrefijo(cbCisternaActiva, cis.getId());
                notificar("Ingresa a bahia de carga (FIFO): " + cis.getId() + " [" + cis.getPlaca() + "]");
            } else {
                mostrarEstado("No hay cisternas esperando en la cola de carga.");
            }
        });

        botCis.add(new JLabel("Cisterna:"));
        botCis.add(cbCisternaEncolar);
        botCis.add(btnEncCis);
        botCis.add(btnAtCis);
        pColaCis.add(botCis, BorderLayout.SOUTH);

        tabsFifo.addTab("Turnos Empleados", pTurnos);
        tabsFifo.addTab("Cola Cisternas", pColaCis);
        p.add(tabsFifo, BorderLayout.CENTER);
        return p;
    }

    // ==================== 2. PILA LIFO DE COMPARTIMENTOS DE CISTERNA ====================

    private JPanel crearTarjetaCompartimentosLifo() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("2. Pila LIFO: Llenado y Vaciado de Compartimentos de Cisterna"));

        JPanel sup = new JPanel(new BorderLayout(6, 4));
        sup.setBackground(TemaYPFB.PANEL_BLANCO);

        JPanel filaCis = new JPanel(new BorderLayout(4, 0));
        filaCis.setBackground(TemaYPFB.PANEL_BLANCO);
        cbCisternaActiva.addActionListener(e -> {
            if (!actualizandoCombos) refrescarTablaCompartimentos();
        });
        JButton btnNuevaCis = TemaYPFB.crearBotonCompacto("+ Cisterna", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        btnNuevaCis.addActionListener(e -> dialogoNuevaCisterna());
        filaCis.add(new JLabel("Cisterna:"), BorderLayout.WEST);
        filaCis.add(cbCisternaActiva, BorderLayout.CENTER);
        filaCis.add(btnNuevaCis, BorderLayout.EAST);

        barraCapacidad.setStringPainted(true);
        barraCapacidad.setForeground(TemaYPFB.VERDE_OK);
        lblEstadoCisterna.setFont(TemaYPFB.FUENTE_PEQUENA);
        lblEstadoCisterna.setForeground(TemaYPFB.TEXTO_SUAVE);

        sup.add(filaCis, BorderLayout.NORTH);
        sup.add(barraCapacidad, BorderLayout.CENTER);
        sup.add(lblEstadoCisterna, BorderLayout.SOUTH);

        JTable tComp = new JTable(modeloCompartimentos);
        TemaYPFB.estilizarTabla(tComp);

        JPanel inf = new JPanel(new GridBagLayout());
        inf.setBackground(TemaYPFB.PANEL_BLANCO);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.fill = GridBagConstraints.HORIZONTAL;
        cbPlantaCarga.setPrototypeDisplayValue("Valle Hermoso");
        cbDestinoCarga.setPrototypeDisplayValue("Puerto Suarez");

        c.gridx = 0; c.gridy = 0; c.weightx = 0.35; inf.add(cbCombustible, c);
        c.gridx = 1; c.weightx = 0.20; inf.add(txtLitrosComp, c);
        c.gridx = 2; c.weightx = 0.22; inf.add(cbPlantaCarga, c);
        c.gridx = 3; c.weightx = 0.23; inf.add(cbDestinoCarga, c);

        JPanel botLifo = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        botLifo.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnApilar = TemaYPFB.crearBotonCompacto("Apilar Carga (Llenar)", TemaYPFB.VERDE_OK, Color.WHITE);
        JButton btnDesapilar = TemaYPFB.crearBotonCompacto("Desapilar Tope (Vaciar LIFO)", TemaYPFB.NARANJA_AVISO, Color.WHITE);
        JButton btnVerTope = TemaYPFB.crearBotonCompacto("Ver Tope", TemaYPFB.AZUL_OSCURO, Color.WHITE);

        btnApilar.addActionListener(e -> {
            String idCis = extraerId(cbCisternaActiva);
            String comb = (String) cbCombustible.getSelectedItem();
            String planta = (String) cbPlantaCarga.getSelectedItem();
            String dest = (String) cbDestinoCarga.getSelectedItem();
            double litros = leerDouble(txtLitrosComp.getText(), -1);
            if (litros <= 0) {
                JOptionPane.showMessageDialog(this, "Ingrese una cantidad de litros valida (> 0).", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String res = sys.planta().llenarCompartimentoCisterna(idCis, comb, litros, planta, dest);
            notificar(res);
        });
        btnDesapilar.addActionListener(e -> {
            String idCis = extraerId(cbCisternaActiva);
            String res = sys.planta().vaciarCompartimentoCisterna(idCis);
            notificar(res);
        });
        btnVerTope.addActionListener(e -> {
            Cisterna cis = sys.planta().buscarCisterna(extraerId(cbCisternaActiva));
            CompartimentoCisterna tope = cis != null ? cis.verTope() : null;
            mostrarEstado(tope != null ? "Tope actual (proximo en salir LIFO): " + tope : "Cisterna vacia (sin tope).");
        });

        botLifo.add(btnApilar);
        botLifo.add(btnDesapilar);
        botLifo.add(btnVerTope);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 4;
        inf.add(botLifo, c);

        p.add(sup, BorderLayout.NORTH);
        p.add(new JScrollPane(tComp), BorderLayout.CENTER);
        p.add(inf, BorderLayout.SOUTH);
        return p;
    }

    // ==================== 3. COLA DE PRIORIDAD (DESPACHOS URGENTES) ====================

    private JPanel crearTarjetaColaPrioridad() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("3. Cola de Prioridad: Despachos Urgentes (Bajo Stock)"));

        JTable tPrio = new JTable(modeloPrioridad);
        TemaYPFB.estilizarTabla(tPrio);
        p.add(new JScrollPane(tPrio), BorderLayout.CENTER);

        JPanel inf = new JPanel(new GridBagLayout());
        inf.setBackground(TemaYPFB.PANEL_BLANCO);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 2, 2, 2);
        c.fill = GridBagConstraints.HORIZONTAL;
        cbPlantaUrgente.setPrototypeDisplayValue("Valle Hermoso");
        cbDestinoUrgente.setPrototypeDisplayValue("Puerto Suarez");

        c.gridx = 0; c.gridy = 0; c.weightx = 0.38; inf.add(cbPlantaUrgente, c);
        c.gridx = 1; c.weightx = 0.38; inf.add(cbDestinoUrgente, c);
        c.gridx = 2; c.weightx = 0.24; inf.add(txtLitrosUrgente, c);

        JPanel botPrio = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        botPrio.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnDetectar = TemaYPFB.crearBotonCompacto("Detectar Stock <= 30%", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnInsertar = TemaYPFB.crearBotonCompacto("+ Urgente", TemaYPFB.NARANJA_AVISO, Color.WHITE);
        JButton btnExtraer = TemaYPFB.crearBotonCompacto("Despachar Mas Urgente", TemaYPFB.ROJO_ALERTA, Color.WHITE);

        btnDetectar.addActionListener(e -> {
            String planta = (String) cbPlantaUrgente.getSelectedItem();
            int n = sys.planta().detectarBajoStockYEncolar(planta, 30.0);
            notificar("Cola de prioridad actualizada: " + n + " destinos criticos ordenados por menor % de stock.");
        });
        btnInsertar.addActionListener(e -> {
            String planta = (String) cbPlantaUrgente.getSelectedItem();
            String dest = (String) cbDestinoUrgente.getSelectedItem();
            double litros = leerDouble(txtLitrosUrgente.getText(), 4000);
            PedidoDespacho ped = sys.planta().insertarDespachoUrgenteManual(planta, dest, litros);
            notificar(ped != null ? "Insertado con prioridad (" + String.format("%.1f%%", ped.getPorcentajeStockAlCrear()) + "): " + ped.getIdPedido()
                                  : "No se pudo insertar el pedido urgente.");
        });
        btnExtraer.addActionListener(e -> {
            PedidoDespacho ped = sys.planta().extraerYDespacharMasUrgente();
            notificar(ped != null ? "Extraido y atendido mas urgente: " + ped
                                  : "No hay pedidos pendientes en la Cola de Prioridad.");
        });

        botPrio.add(btnDetectar);
        botPrio.add(btnInsertar);
        botPrio.add(btnExtraer);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 3;
        inf.add(botPrio, c);
        p.add(inf, BorderLayout.SOUTH);
        return p;
    }

    // ==================== 4. PILA DE HISTORIAL CON DESHACER (LIFO) ====================

    private JPanel crearTarjetaHistorialLifo() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("4. Pila de Historial de Operaciones (Opcion Deshacer LIFO)"));

        JTable tHist = new JTable(modeloHistorial);
        TemaYPFB.estilizarTabla(tHist);
        p.add(new JScrollPane(tHist), BorderLayout.CENTER);

        JPanel botHist = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 3));
        botHist.setBackground(TemaYPFB.PANEL_BLANCO);
        JButton btnDeshacer = TemaYPFB.crearBoton("Deshacer Ultima Accion (Revertir Tope LIFO)", TemaYPFB.MORADO_TRAZO, Color.WHITE);
        btnDeshacer.addActionListener(e -> {
            String msg = sys.planta().deshacerUltimaOperacion();
            notificar(msg);
        });
        botHist.add(btnDeshacer);
        p.add(botHist, BorderLayout.SOUTH);
        return p;
    }

    private void dialogoNuevaCisterna() {
        JTextField fId = new JTextField(String.format("CIS-%02d", sys.planta().getCisternas().nroElem() + 1));
        JTextField fPlaca = new JTextField("6400-YPF");
        JComboBox<String> fCond = new JComboBox<>();
        for (NodoD q = sys.servicios().getConductores().getCabecera(); q != null; q = q.getSig()) {
            Conductor c = (Conductor) q.getDato();
            fCond.addItem(c.getId() + " - " + c.getNombre());
        }
        JComboBox<String> fUbic = new JComboBox<>();
        for (int i = 0; i < cbPlantaCarga.getItemCount(); i++) fUbic.addItem(cbPlantaCarga.getItemAt(i));
        JTextField fCap = new JTextField("24000");
        JTextField fComp = new JTextField("4");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("ID Cisterna:")); form.add(fId);
        form.add(new JLabel("Placa:")); form.add(fPlaca);
        form.add(new JLabel("Conductor:")); form.add(fCond);
        form.add(new JLabel("Planta base:")); form.add(fUbic);
        form.add(new JLabel("Capacidad maxima (L):")); form.add(fCap);
        form.add(new JLabel("Nro. compartimentos:")); form.add(fComp);

        if (JOptionPane.showConfirmDialog(this, form, "Registrar Nueva Cisterna",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String id = fId.getText().trim();
        String placa = fPlaca.getText().trim();
        String condId = extraerId(fCond);
        String ubic = (String) fUbic.getSelectedItem();
        double cap = leerDouble(fCap.getText(), 24000);
        int maxC = (int) Math.max(1, Math.round(leerDouble(fComp.getText(), 4)));
        Cisterna nueva = new Cisterna(id, placa, condId, ubic, cap, maxC);
        if (!sys.planta().registrarCisterna(nueva)) {
            JOptionPane.showMessageDialog(this, "ID de cisterna duplicado o invalido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        notificar("Nueva cisterna registrada: " + nueva.getId() + " (" + nueva.getPlaca() + ")");
    }

    private void notificar(String mensaje) {
        mostrarEstado(mensaje);
        onCambio.run();
    }

    private void mostrarEstado(String mensaje) {
        lblUltimoResultado.setText(mensaje);
        if (mensaje.startsWith("ERROR") || mensaje.startsWith("CAPACIDAD") || mensaje.startsWith("STOCK")) {
            lblUltimoResultado.setForeground(TemaYPFB.ROJO_ALERTA);
        } else if (mensaje.startsWith("DESHECHO")) {
            lblUltimoResultado.setForeground(TemaYPFB.MORADO_TRAZO);
        } else {
            lblUltimoResultado.setForeground(TemaYPFB.AZUL_OSCURO);
        }
    }

    public void refrescar(SistemaYPFB sysActual) {
        this.sys = sysActual;
        actualizandoCombos = true;
        try {
            String prevCisAct = extraerId(cbCisternaActiva);
            String prevEmp = extraerId(cbEmpleadoTurno);
            String prevPlanta = (String) cbPlantaCarga.getSelectedItem();
            String prevDest = (String) cbDestinoCarga.getSelectedItem();

            cbEmpleadoTurno.removeAllItems();
            recolectarEmpleadosArbol(sys.arbolEmpleados().getP(), cbEmpleadoTurno);
            if (prevEmp != null) seleccionarPorPrefijo(cbEmpleadoTurno, prevEmp);

            cbPlantaTurno.removeAllItems();
            cbPlantaCarga.removeAllItems();
            cbPlantaUrgente.removeAllItems();
            cbDestinoCarga.removeAllItems();
            cbDestinoUrgente.removeAllItems();

            Grafo g = sys.mapa().getGrafo();
            for (int i = 0; i < g.nroVertices(); i++) {
                VerticeG v = g.getVertice(i);
                if ("PLANTA".equalsIgnoreCase(v.getTipo())) {
                    cbPlantaTurno.addItem(v.getNombre());
                    cbPlantaCarga.addItem(v.getNombre());
                    cbPlantaUrgente.addItem(v.getNombre());
                } else {
                    cbDestinoCarga.addItem(v.getNombre());
                    cbDestinoUrgente.addItem(v.getNombre());
                }
            }
            if (prevPlanta != null) cbPlantaCarga.setSelectedItem(prevPlanta);
            if (prevDest != null) cbDestinoCarga.setSelectedItem(prevDest);

            cbCisternaActiva.removeAllItems();
            cbCisternaEncolar.removeAllItems();
            for (NodoD q = sys.planta().getCisternas().getP(); q != null; q = q.getSig()) {
                Cisterna c = (Cisterna) q.getDato();
                String item = c.getId() + " - " + c.getPlaca() + " (" + c.getUbicacionActual() + ")";
                cbCisternaActiva.addItem(item);
                cbCisternaEncolar.addItem(item);
            }
            if (prevCisAct != null) seleccionarPorPrefijo(cbCisternaActiva, prevCisAct);
        } finally {
            actualizandoCombos = false;
        }

        // Poblar tablas
        modeloTurnos.setRowCount(0);
        ListaDoble turnos = sys.planta().obtenerTurnosEnOrden();
        int idx = 1;
        for (NodoD q = turnos.getP(); q != null; q = q.getSig()) {
            TurnoPlanta t = (TurnoPlanta) q.getDato();
            modeloTurnos.addRow(new Object[]{
                    idx == 1 ? "1 [FRENTE]" : String.valueOf(idx),
                    t.getIdTurno(), t.getEmpleadoId() + " - " + t.getNombreEmpleado(),
                    t.getRol(), t.getPlanta(), t.getTarea(), t.getHoraIngreso()
            });
            idx++;
        }

        modeloColaCisternas.setRowCount(0);
        ListaDoble colaCis = sys.planta().obtenerColaCisternasEnOrden();
        idx = 1;
        for (NodoD q = colaCis.getP(); q != null; q = q.getSig()) {
            Cisterna c = (Cisterna) q.getDato();
            modeloColaCisternas.addRow(new Object[]{
                    idx == 1 ? "1 [FRENTE]" : String.valueOf(idx),
                    c.getId(), c.getPlaca(), c.getConductorId(), c.getUbicacionActual(),
                    String.format("%.0f / %.0f L", c.getLitrosCargados(), c.getCapacidadMaximaLitros())
            });
            idx++;
        }

        modeloPrioridad.setRowCount(0);
        ListaDoble urgentes = sys.planta().getDespachosUrgentes().obtenerElementosEnOrden();
        idx = 1;
        for (NodoD q = urgentes.getP(); q != null; q = q.getSig()) {
            PedidoDespacho ped = (PedidoDespacho) q.getDato();
            modeloPrioridad.addRow(new Object[]{
                    idx == 1 ? "#1 CRITICO" : "#" + idx,
                    ped.getIdPedido(), ped.getPlantaOrigen(), ped.getDestino(),
                    String.format("%.0f L", ped.getLitrosSolicitados()),
                    String.format("%.1f%%", ped.getPorcentajeStockAlCrear())
            });
            idx++;
        }

        refrescarTablaCompartimentos();

        modeloHistorial.setRowCount(0);
        ListaDoble hist = sys.planta().obtenerHistorialDesdeTope();
        idx = 1;
        for (NodoD q = hist.getP(); q != null; q = q.getSig()) {
            OperacionHistorial op = (OperacionHistorial) q.getDato();
            modeloHistorial.addRow(new Object[]{
                    idx == 1 ? "[TOPE]" : String.valueOf(idx),
                    op.getIdOperacion(), op.getFechaHora(), op.getTipo(), op.getDescripcion()
            });
            idx++;
        }
    }

    private void refrescarTablaCompartimentos() {
        modeloCompartimentos.setRowCount(0);
        Cisterna cis = sys.planta().buscarCisterna(extraerId(cbCisternaActiva));
        if (cis == null) {
            barraCapacidad.setValue(0);
            barraCapacidad.setString("Sin cisterna");
            lblEstadoCisterna.setText("Sin cisterna seleccionada");
            return;
        }
        double cargados = cis.getLitrosCargados();
        double cap = cis.getCapacidadMaximaLitros();
        int pct = cap > 0 ? (int) Math.round((cargados * 100.0) / cap) : 0;
        barraCapacidad.setValue(Math.min(100, pct));
        barraCapacidad.setString(String.format("%.0f / %.0f L (%d%%) — Compartimentos: %d/%d",
                cargados, cap, pct, cis.nroCompartimentosOcupados(), cis.getMaxCompartimentos()));
        barraCapacidad.setForeground(pct >= 90 ? TemaYPFB.NARANJA_AVISO : TemaYPFB.VERDE_OK);
        lblEstadoCisterna.setText("Conductor: " + cis.getConductorId() + " | Ubicacion: " + cis.getUbicacionActual()
                + " | El ultimo cargado (TOPE) se descarga primero (LIFO).");

        ListaDoble comps = cis.listarDesdeTope();
        int idx = 1;
        for (NodoD q = comps.getP(); q != null; q = q.getSig()) {
            CompartimentoCisterna c = (CompartimentoCisterna) q.getDato();
            modeloCompartimentos.addRow(new Object[]{
                    idx == 1 ? "[TOPE - Sale 1ro]" : "Nivel " + idx,
                    "Comp #" + c.getNumero(),
                    c.getTipoCombustible(),
                    String.format("%.0f L", c.getLitros()),
                    c.getPlantaOrigen() + " -> " + c.getDestino()
            });
            idx++;
        }
    }

    private void recolectarEmpleadosArbol(VerticeN v, JComboBox<String> combo) {
        if (v == null) return;
        if (v.getDato() instanceof UsuarioSistema) {
            UsuarioSistema u = (UsuarioSistema) v.getDato();
            combo.addItem(u.getId() + " - " + u.getNombre());
        }
        for (Nodo h = v.getHijos().getP(); h != null; h = h.getSig()) {
            recolectarEmpleadosArbol((VerticeN) h.getDato(), combo);
        }
    }

    private String extraerId(JComboBox<String> cb) {
        Object sel = cb.getSelectedItem();
        if (sel == null) return "";
        return String.valueOf(sel).split(" - ")[0].trim();
    }

    private void seleccionarPorPrefijo(JComboBox<String> cb, String id) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).startsWith(id + " - ")) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    private double leerDouble(String s, double def) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (Exception e) {
            return def;
        }
    }
}
