package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import ypfb.persistencia.PersistenciaSistema;
import ypfb.servicio.SistemaYPFB;

/** Ventana principal de la interfaz grafica Swing del sistema YPFB con persistencia serializada. */
public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private SistemaYPFB sys;
    private String rutaArchivoActual;

    private final JTabbedPane tabs = new JTabbedPane();
    private final PanelMapaGrafo panelMapa;
    private final PanelOperacionesUnificado panelOperaciones;
    private final PanelAuditoria panelAuditoria;

    private final JCheckBox chkAutoGuardar = new JCheckBox("Auto-guardar", true);
    private final JLabel lblEstado = new JLabel();
    private final JLabel lblArchivo = new JLabel();

    public VentanaPrincipal(SistemaYPFB sys, String rutaInicial) {
        super("YPFB — Sistema de Distribucion de Combustible y Penalizaciones");
        this.sys = sys;
        this.rutaArchivoActual = rutaInicial;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 580));
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int ancho = Math.min(1320, Math.max(920, pantalla.width - 30));
        int alto = Math.min(820, Math.max(600, pantalla.height - 30));
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Runnable onCambio = this::manejarCambioDeDatos;

        this.panelMapa = new PanelMapaGrafo(sys, onCambio);
        this.panelOperaciones = new PanelOperacionesUnificado(sys, onCambio);
        this.panelAuditoria = new PanelAuditoria(sys, onCambio);

        add(crearCabecera(), BorderLayout.NORTH);

        tabs.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 13));
        tabs.addTab("1. Mapa de Bolivia y Grafo", panelMapa);
        tabs.addTab("2. Empleados, Planta, Castigos y Apelaciones", panelOperaciones);
        tabs.addTab("3. Consola, Auditoria y Reportes", panelAuditoria);
        add(tabs, BorderLayout.CENTER);

        add(crearBarraEstado(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                alCerrarVentana();
            }
        });

        actualizarBarraEstado("Datos cargados correctamente.");
    }

    private JPanel crearCabecera() {
        JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setBackground(TemaYPFB.AZUL_OSCURO);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, TemaYPFB.AMARILLO_YPFB),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setOpaque(false);
        JLabel lblTit = new JLabel("YPFB — Red Nacional de Combustible y Penalizaciones");
        lblTit.setFont(TemaYPFB.FUENTE_TITULO);
        lblTit.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("INF-131 | Estructuras Propias, Arboles N-arios, Mapa de Bolivia y Serializacion");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(203, 213, 225));
        titulos.add(lblTit, BorderLayout.NORTH);
        titulos.add(lblSub, BorderLayout.SOUTH);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        barraAcciones.setOpaque(false);

        chkAutoGuardar.setOpaque(false);
        chkAutoGuardar.setForeground(Color.WHITE);
        chkAutoGuardar.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton btnGuardar = TemaYPFB.crearBoton("Guardar", TemaYPFB.AMARILLO_YPFB, TemaYPFB.AZUL_OSCURO);
        JButton btnGuardarComo = TemaYPFB.crearBoton("Guardar como", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnCargar = TemaYPFB.crearBoton("Cargar", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnDemo = TemaYPFB.crearBoton("Demo", TemaYPFB.VERDE_OK, Color.WHITE);
        JButton btnReiniciar = TemaYPFB.crearBoton("Reiniciar", TemaYPFB.ROJO_ALERTA, Color.WHITE);

        btnGuardar.addActionListener(e -> guardarEnRutaActual(true));
        btnGuardarComo.addActionListener(e -> guardarComo());
        btnCargar.addActionListener(e -> cargarDesdeArchivo());
        btnDemo.addActionListener(e -> ejecutarDemo());
        btnReiniciar.addActionListener(e -> reiniciarSistema());

        barraAcciones.add(chkAutoGuardar);
        barraAcciones.add(btnGuardar);
        barraAcciones.add(btnGuardarComo);
        barraAcciones.add(btnCargar);
        barraAcciones.add(btnDemo);
        barraAcciones.add(btnReiniciar);

        header.add(titulos, BorderLayout.WEST);
        header.add(barraAcciones, BorderLayout.EAST);
        return header;
    }

    private JPanel crearBarraEstado() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(new Color(226, 232, 240));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaYPFB.BORDE_SUAVE),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        lblEstado.setFont(TemaYPFB.FUENTE_NORMAL);
        lblEstado.setForeground(TemaYPFB.TEXTO_OSCURO);
        lblArchivo.setFont(TemaYPFB.FUENTE_NORMAL);
        lblArchivo.setForeground(TemaYPFB.TEXTO_SUAVE);
        bar.add(lblEstado, BorderLayout.WEST);
        bar.add(lblArchivo, BorderLayout.EAST);
        return bar;
    }

    private void manejarCambioDeDatos() {
        refrescarTodasLasPestanas();
        if (chkAutoGuardar.isSelected()) {
            guardarEnRutaActual(false);
        } else {
            actualizarBarraEstado("Cambios sin guardar.");
        }
    }

    private void refrescarTodasLasPestanas() {
        panelMapa.refrescar(sys);
        panelOperaciones.refrescar(sys);
        panelAuditoria.refrescar(sys);
    }

    private void guardarEnRutaActual(boolean mostrarDialogo) {
        try {
            PersistenciaSistema.guardar(sys, rutaArchivoActual);
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            actualizarBarraEstado("Serializado correctamente a las " + hora);
            if (mostrarDialogo) {
                JOptionPane.showMessageDialog(this,
                        "Estado del sistema guardado mediante serializacion en:\n" + new File(rutaArchivoActual).getAbsolutePath(),
                        "Persistencia Guardada", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(),
                    "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarComo() {
        JFileChooser fc = new JFileChooser(new File(rutaArchivoActual).getAbsoluteFile().getParentFile());
        fc.setFileFilter(new FileNameExtensionFilter("Archivo serializado YPFB (*.ser)", "ser"));
        fc.setSelectedFile(new File("sistema_ypfb.ser"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = fc.getSelectedFile().getAbsolutePath();
            if (!ruta.toLowerCase().endsWith(".ser")) ruta += ".ser";
            rutaArchivoActual = ruta;
            guardarEnRutaActual(true);
        }
    }

    private void cargarDesdeArchivo() {
        JFileChooser fc = new JFileChooser(new File(rutaArchivoActual).getAbsoluteFile().getParentFile());
        fc.setFileFilter(new FileNameExtensionFilter("Archivo serializado YPFB (*.ser)", "ser"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = fc.getSelectedFile().getAbsolutePath();
            try {
                this.sys = PersistenciaSistema.cargar(ruta);
                this.rutaArchivoActual = ruta;
                refrescarTodasLasPestanas();
                actualizarBarraEstado("Archivo serializado cargado exitosamente.");
                JOptionPane.showMessageDialog(this, "Datos restaurados desde:\n" + ruta,
                        "Carga Exitosa", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo deserializar el archivo:\n" + ex.getMessage(),
                        "Error al Cargar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ejecutarDemo() {
        int conf = JOptionPane.showConfirmDialog(this,
                "Se ejecutaran los 4 casos integrados de demostracion (Incidencia leve, grave con escalamiento,\n"
                + "liberacion por justificacion y corte vial automatico). ¿Desea continuar?",
                "Ejecutar Demostracion Integrada", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        String salida = TemaYPFB.capturarSalida(() -> sys.ejecutarDemostracionIntegrada());
        manejarCambioDeDatos();
        panelAuditoria.mostrarSalidaDemo(salida);
        tabs.setSelectedIndex(2);
    }

    private void reiniciarSistema() {
        int conf = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea reiniciar todos los datos a su estado inicial por defecto?\n"
                + "Se sobreescribira el archivo serializado actual.",
                "Confirmar Reinicio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            this.sys = PersistenciaSistema.reiniciarPorDefecto(rutaArchivoActual);
            refrescarTodasLasPestanas();
            actualizarBarraEstado("Sistema reiniciado a datos iniciales y guardado.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al reiniciar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alCerrarVentana() {
        try {
            PersistenciaSistema.guardar(sys, rutaArchivoActual);
        } catch (IOException ex) {
            int r = JOptionPane.showConfirmDialog(this,
                    "No se pudo guardar automaticamente (" + ex.getMessage() + "). ¿Salir de todos modos?",
                    "Aviso al Salir", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        dispose();
        System.exit(0);
    }

    private void actualizarBarraEstado(String mensaje) {
        lblEstado.setText("Estado: " + mensaje + "   |   Cisternas: " + sys.planta().getCisternas().nroElem()
                + "   |   Conductores: " + sys.servicios().getConductores().nroElem()
                + "   |   Incidencias: " + sys.servicios().getIncidencias().nroElem()
                + "   |   Penalizaciones: " + sys.servicios().getPenalizaciones().nroElem());
        lblArchivo.setText("Persistencia (.ser): " + rutaArchivoActual);
    }
}
