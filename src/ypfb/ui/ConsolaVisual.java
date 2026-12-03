package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.Timer;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * Componente visual moderno de consola oscura con barra de terminal,
 * colores semanticos, ajuste de linea configurable y acciones rapidas (Copiar / Limpiar).
 */
public class ConsolaVisual extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JLabel lblTitulo;
    private final JLabel lblBadge;
    private final JLabel lblPieIzq;
    private final JLabel lblPieDer;
    private final JButton btnAjuste;
    private final JButton btnCopiar;
    private final JTextPane areaTexto;
    private boolean ajusteLinea = true;
    private int totalLineas = 0;

    public ConsolaVisual(String titulo) {
        setLayout(new BorderLayout());
        setBackground(TemaYPFB.CONSOLA_FONDO);
        setBorder(BorderFactory.createLineBorder(TemaYPFB.CONSOLA_BORDE, 1));
        setMinimumSize(new Dimension(280, 150));

        // 1. Barra superior estilo terminal moderno (layout flexible sin solapamientos)
        JPanel cabecera = new JPanel(new BorderLayout(6, 0));
        cabecera.setBackground(TemaYPFB.CONSOLA_BARRA);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaYPFB.CONSOLA_BORDE),
                BorderFactory.createEmptyBorder(6, 10, 6, 8)));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        izq.setOpaque(false);
        izq.add(crearPuntosVentana());

        lblBadge = new JLabel("LISTO");
        lblBadge.setOpaque(true);
        lblBadge.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 10));
        lblBadge.setBackground(new Color(22, 68, 56));
        lblBadge.setForeground(TemaYPFB.CONSOLA_VERDE);
        lblBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        izq.add(lblBadge);

        lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(new Font(TemaYPFB.FUENTE_SUBTITULO.getFamily(), Font.BOLD, 11));
        lblTitulo.setForeground(TemaYPFB.CONSOLA_TEXTO);
        lblTitulo.setMinimumSize(new Dimension(40, 16));

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        der.setOpaque(false);

        btnAjuste = TemaYPFB.crearBotonCompacto("Ajuste", new Color(36, 51, 78), TemaYPFB.CONSOLA_TEXTO);
        btnCopiar = TemaYPFB.crearBotonCompacto("Copiar", new Color(36, 51, 78), TemaYPFB.CONSOLA_CIAN);
        JButton btnLimpiar = TemaYPFB.crearBotonCompacto("Limpiar", new Color(68, 34, 46), TemaYPFB.CONSOLA_ROJO);

        btnAjuste.setToolTipText("Activar o desactivar ajuste de linea");
        btnAjuste.addActionListener(e -> setAjusteLinea(!ajusteLinea));
        btnCopiar.addActionListener(e -> copiarAlPortapapeles());
        btnLimpiar.addActionListener(e -> limpiar());

        der.add(btnAjuste);
        der.add(btnCopiar);
        der.add(btnLimpiar);

        cabecera.add(izq, BorderLayout.WEST);
        cabecera.add(lblTitulo, BorderLayout.CENTER);
        cabecera.add(der, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        // 2. Area de texto enriquecida con soporte de wrap / no-wrap
        areaTexto = new JTextPane() {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return ajusteLinea;
            }
        };
        areaTexto.setEditable(false);
        areaTexto.setBackground(TemaYPFB.CONSOLA_FONDO);
        areaTexto.setForeground(TemaYPFB.CONSOLA_TEXTO);
        areaTexto.setCaretColor(TemaYPFB.CONSOLA_CIAN);
        areaTexto.setSelectionColor(new Color(37, 99, 235, 130));
        areaTexto.setSelectedTextColor(Color.WHITE);
        areaTexto.setFont(TemaYPFB.FUENTE_MONO);
        areaTexto.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(areaTexto);
        scroll.setBorder(null);
        TemaYPFB.estilizarScrollOscuro(scroll);
        add(scroll, BorderLayout.CENTER);

        // 3. Pie compacto de estado
        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setBackground(TemaYPFB.CONSOLA_BARRA);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaYPFB.CONSOLA_BORDE),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));

        lblPieIzq = new JLabel("YPFB Terminal • INF-131");
        lblPieIzq.setFont(new Font(TemaYPFB.FUENTE_MONO.getFamily(), Font.PLAIN, 10));
        lblPieIzq.setForeground(TemaYPFB.CONSOLA_MUTED);

        lblPieDer = new JLabel("0 lineas");
        lblPieDer.setFont(new Font(TemaYPFB.FUENTE_MONO.getFamily(), Font.PLAIN, 10));
        lblPieDer.setForeground(TemaYPFB.CONSOLA_MUTED);

        pie.add(lblPieIzq, BorderLayout.WEST);
        pie.add(lblPieDer, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    private JPanel crearPuntosVentana() {
        JPanel dots = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval(0, 3, 9, 9);
                g2.setColor(new Color(245, 158, 11));
                g2.fillOval(14, 3, 9, 9);
                g2.setColor(new Color(34, 197, 94));
                g2.fillOval(28, 3, 9, 9);
                g2.dispose();
            }
        };
        dots.setOpaque(false);
        dots.setPreferredSize(new Dimension(40, 15));
        return dots;
    }

    public void setAjusteLinea(boolean activar) {
        this.ajusteLinea = activar;
        btnAjuste.setText(activar ? "Ajuste" : "Scroll H");
        areaTexto.revalidate();
        areaTexto.repaint();
    }

    public void setEstado(String etiqueta, Color acento) {
        lblBadge.setText(etiqueta == null ? "LISTO" : etiqueta.toUpperCase());
        Color c = (acento == null) ? TemaYPFB.CONSOLA_VERDE : acento;
        lblBadge.setForeground(c);
        lblBadge.setBackground(new Color(
                Math.max(15, c.getRed() / 5),
                Math.max(20, c.getGreen() / 5),
                Math.max(30, c.getBlue() / 5)));
    }

    public void limpiar() {
        areaTexto.setText("");
        totalLineas = 0;
        actualizarPie("Consola limpia");
        setEstado("LISTO", TemaYPFB.CONSOLA_VERDE);
    }

    public void mostrarBienvenida(String[] lineasAyuda) {
        limpiar();
        setAjusteLinea(true);
        agregarTexto("  YPFB • Consola de Analisis y Operaciones\n", TemaYPFB.CONSOLA_ORO, true);
        agregarTexto("  ────────────────────────────────────────────────────────\n", TemaYPFB.CONSOLA_BORDE, false);
        for (int i = 0; i < lineasAyuda.length; i++) {
            agregarTexto("  ▸ ", TemaYPFB.CONSOLA_CIAN, true);
            agregarTexto(lineasAyuda[i] + "\n", TemaYPFB.CONSOLA_MUTED, false);
        }
        irAlInicio();
    }

    public void iniciarBloque(String titulo, String etiquetaEstado, Color colorEstado) {
        limpiar();
        setEstado(etiquetaEstado, colorEstado);
        String hora = LocalTime.now().format(HORA_FMT);
        agregarTexto("[" + hora + "] ", TemaYPFB.CONSOLA_MUTED, false);
        agregarTexto("▸ " + titulo + "\n", TemaYPFB.CONSOLA_ORO, true);
        agregarTexto("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n", TemaYPFB.CONSOLA_BORDE, false);
        actualizarPie("Ultima ejecucion: " + hora);
    }

    public void agregarSubtitulo(String texto) {
        agregarTexto("\n  " + texto + "\n", TemaYPFB.CONSOLA_CIAN, true);
    }

    public void agregarSeparador() {
        agregarTexto("  ────────────────────────────────────────────────────────\n", TemaYPFB.CONSOLA_BORDE, false);
    }

    public void agregarDato(String clave, String valor, Color colorValor) {
        agregarTexto(String.format("  %-15s : ", clave), TemaYPFB.CONSOLA_MUTED, false);
        agregarTexto(valor + "\n", colorValor != null ? colorValor : TemaYPFB.CONSOLA_TEXTO, true);
    }

    public void agregarRuta(String etiqueta, String[] nodos) {
        agregarTexto("  " + etiqueta + ":\n    ", TemaYPFB.CONSOLA_MUTED, false);
        for (int i = 0; i < nodos.length; i++) {
            Color colorNodo = (i == 0 || i == nodos.length - 1) ? TemaYPFB.CONSOLA_ORO : TemaYPFB.CONSOLA_VERDE;
            agregarTexto(nodos[i], colorNodo, true);
            if (i < nodos.length - 1) {
                agregarTexto("  →  ", TemaYPFB.CONSOLA_MORADO, true);
            }
        }
        agregarTexto("\n", TemaYPFB.CONSOLA_TEXTO, false);
    }

    public void agregarExito(String texto) {
        agregarTexto("  [OK] ", TemaYPFB.CONSOLA_VERDE, true);
        agregarTexto(texto + "\n", TemaYPFB.CONSOLA_TEXTO, false);
    }

    public void agregarAviso(String texto) {
        agregarTexto("  [!] ", TemaYPFB.CONSOLA_NARANJA, true);
        agregarTexto(texto + "\n", TemaYPFB.CONSOLA_NARANJA, false);
    }

    public void agregarError(String texto) {
        agregarTexto("  [X] ", TemaYPFB.CONSOLA_ROJO, true);
        agregarTexto(texto + "\n", TemaYPFB.CONSOLA_ROJO, true);
    }

    public void agregarInfo(String texto) {
        agregarTexto("  • ", TemaYPFB.CONSOLA_CIAN, true);
        agregarTexto(texto + "\n", TemaYPFB.CONSOLA_TEXTO, false);
    }

    public void agregarLinea(String texto, Color color, boolean negrita) {
        agregarTexto(texto + "\n", color, negrita);
    }

    /** Colorea automaticamente texto plano capturado de los metodos de consola del sistema. */
    public void agregarSalidaColoreada(String salidaCruda) {
        if (salidaCruda == null || salidaCruda.isBlank()) {
            agregarAviso("Sin salida registrada.");
            return;
        }
        String[] lineas = salidaCruda.replace("\r", "").split("\n");
        for (int i = 0; i < lineas.length; i++) {
            String lin = lineas[i];
            String up = lin.toUpperCase();
            if (lin.trim().startsWith("===") || lin.trim().startsWith("DEMOSTRACION")
                    || (lin.trim().length() > 2 && Character.isDigit(lin.trim().charAt(0)) && lin.trim().contains(")"))) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_ORO, true);
            } else if (lin.trim().startsWith("---")) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_CIAN, true);
            } else if (up.contains("BLOQUEADA") || up.contains("RECHAZADA") || up.contains("ERROR")
                    || up.contains("NO EXISTE") || up.contains("NO SE PUDO") || up.contains("ESCALA A GERENCIA")) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_ROJO, up.contains("BLOQUEADA") || up.contains("RECHAZADA"));
            } else if (up.contains("APROBADA") || up.contains("HABILITADA") || up.contains("LIBERADO: SI")
                    || up.contains("EXONERADA") || up.contains("TOTAL RED BASE")) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_VERDE, true);
            } else if (lin.contains("+--")) {
                int idx = lin.indexOf("+--");
                agregarTexto(lin.substring(0, idx + 3), TemaYPFB.CONSOLA_MORADO, true);
                agregarTexto(lin.substring(idx + 3) + "\n", TemaYPFB.CONSOLA_TEXTO, false);
            } else if (lin.trim().startsWith("[A*]") || lin.trim().startsWith("[Dijkstra]")) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_CIAN, true);
            } else if (up.contains("AVISO") || up.contains("REQUIERE") || up.contains("SUSPENDIDA")) {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_NARANJA, false);
            } else {
                agregarTexto(lin + "\n", TemaYPFB.CONSOLA_TEXTO, false);
            }
        }
        irAlInicio();
    }

    public void agregarTexto(String texto, Color color, boolean negrita) {
        StyledDocument doc = areaTexto.getStyledDocument();
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setFontFamily(attrs, TemaYPFB.FUENTE_MONO.getFamily());
        StyleConstants.setFontSize(attrs, 12);
        StyleConstants.setForeground(attrs, color != null ? color : TemaYPFB.CONSOLA_TEXTO);
        StyleConstants.setBold(attrs, negrita);
        try {
            doc.insertString(doc.getLength(), texto, attrs);
            for (int i = 0; i < texto.length(); i++) {
                if (texto.charAt(i) == '\n') totalLineas++;
            }
            lblPieDer.setText(totalLineas + " lineas");
        } catch (BadLocationException ignored) {
            // No ocurre al insertar al final
        }
    }

    public void irAlInicio() {
        areaTexto.setCaretPosition(0);
    }

    private void actualizarPie(String texto) {
        lblPieIzq.setText("YPFB Terminal • " + texto);
        lblPieDer.setText(totalLineas + " lineas");
    }

    private void copiarAlPortapapeles() {
        String contenido = areaTexto.getText();
        if (contenido == null || contenido.isEmpty()) return;
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(contenido), null);
            btnCopiar.setText("Copiado!");
            Timer t = new Timer(1300, e -> btnCopiar.setText("Copiar"));
            t.setRepeats(false);
            t.start();
        } catch (Exception ignored) {
            // Portapapeles no disponible en entorno restringido
        }
    }
}
