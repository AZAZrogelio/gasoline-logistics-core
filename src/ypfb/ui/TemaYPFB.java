package ypfb.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;

/** Paleta de colores, fuentes y utilidades visuales compartidas para la UI de YPFB. */
public class TemaYPFB {

    // Colores institucionales y de interfaz clara
    public static final Color AZUL_OSCURO = new Color(15, 41, 66);
    public static final Color AZUL_MEDIO = new Color(29, 78, 122);
    public static final Color AMARILLO_YPFB = new Color(242, 183, 5);
    public static final Color VERDE_OK = new Color(22, 163, 74);
    public static final Color ROJO_ALERTA = new Color(220, 38, 38);
    public static final Color NARANJA_AVISO = new Color(217, 119, 6);
    public static final Color MORADO_TRAZO = new Color(124, 58, 237);
    public static final Color AZUL_MST = new Color(37, 99, 235);
    public static final Color FONDO_CLARO = new Color(241, 245, 249);
    public static final Color PANEL_BLANCO = Color.WHITE;
    public static final Color BORDE_SUAVE = new Color(203, 213, 225);
    public static final Color TEXTO_OSCURO = new Color(30, 41, 59);
    public static final Color TEXTO_SUAVE = new Color(100, 116, 139);
    public static final Color FILA_ZEBRA = new Color(248, 250, 252);

    // Paleta moderna para consola oscura
    public static final Color CONSOLA_FONDO = new Color(13, 19, 33);
    public static final Color CONSOLA_BARRA = new Color(22, 32, 50);
    public static final Color CONSOLA_BORDE = new Color(41, 58, 86);
    public static final Color CONSOLA_TEXTO = new Color(226, 232, 240);
    public static final Color CONSOLA_MUTED = new Color(148, 163, 184);
    public static final Color CONSOLA_CIAN = new Color(56, 189, 248);
    public static final Color CONSOLA_VERDE = new Color(52, 211, 153);
    public static final Color CONSOLA_ORO = new Color(251, 191, 36);
    public static final Color CONSOLA_MORADO = new Color(167, 139, 250);
    public static final Color CONSOLA_ROJO = new Color(248, 113, 113);
    public static final Color CONSOLA_NARANJA = new Color(251, 146, 60);

    private static final String FAMILIA_SANS = elegirFuente(
            new String[]{"Inter", "Ubuntu", "Segoe UI", "DejaVu Sans", "Liberation Sans"}, Font.SANS_SERIF);
    private static final String FAMILIA_MONO = elegirFuente(
            new String[]{"JetBrains Mono", "Fira Code", "Ubuntu Mono", "DejaVu Sans Mono", "Consolas"}, Font.MONOSPACED);

    public static final Font FUENTE_TITULO = new Font(FAMILIA_SANS, Font.BOLD, 16);
    public static final Font FUENTE_SUBTITULO = new Font(FAMILIA_SANS, Font.BOLD, 12);
    public static final Font FUENTE_NORMAL = new Font(FAMILIA_SANS, Font.PLAIN, 12);
    public static final Font FUENTE_PEQUENA = new Font(FAMILIA_SANS, Font.PLAIN, 11);
    public static final Font FUENTE_MONO = new Font(FAMILIA_MONO, Font.PLAIN, 12);
    public static final Font FUENTE_MONO_BOLD = new Font(FAMILIA_MONO, Font.BOLD, 12);

    private TemaYPFB() {
    }

    private static String elegirFuente(String[] candidatas, String defecto) {
        try {
            String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            for (int i = 0; i < candidatas.length; i++) {
                for (int j = 0; j < disponibles.length; j++) {
                    if (disponibles[j].equalsIgnoreCase(candidatas[i])) {
                        return disponibles[j];
                    }
                }
            }
        } catch (Exception ignored) {
            // Entorno headless o sin fuentes del sistema
        }
        return defecto;
    }

    public static JButton crearBoton(String texto, Color fondo, Color textoColor) {
        return crearBotonConEstilo(texto, fondo, textoColor, 11, 6, 12, 8);
    }

    public static JButton crearBotonCompacto(String texto, Color fondo, Color textoColor) {
        return crearBotonConEstilo(texto, fondo, textoColor, 11, 3, 9, 6);
    }

    private static JButton crearBotonConEstilo(String texto, final Color fondoBase, final Color textoColor,
                                               int tamFuente, int padV, int padH, final int radio) {
        final Color fondoHover = ajustarBrillo(fondoBase, 1.12f);
        final Color fondoPress = ajustarBrillo(fondoBase, 0.86f);
        final boolean[] estado = new boolean[]{false, false}; // [0]=hover, [1]=pressed

        JButton b = new JButton(texto) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color colorActual;
                if (!isEnabled()) {
                    colorActual = new Color(180, 190, 205);
                } else if (estado[1]) {
                    colorActual = fondoPress;
                } else if (estado[0]) {
                    colorActual = fondoHover;
                } else {
                    colorActual = fondoBase;
                }
                g2.setColor(colorActual);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
                g2.setColor(colorActual.darker());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        b.setForeground(textoColor);
        b.setFont(new Font(FAMILIA_SANS, Font.BOLD, tamFuente));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                estado[0] = true;
                b.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                estado[0] = false;
                estado[1] = false;
                b.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                estado[1] = true;
                b.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                estado[1] = false;
                b.repaint();
            }
        });
        return b;
    }

    private static Color ajustarBrillo(Color c, float factor) {
        int r = Math.max(0, Math.min(255, Math.round(c.getRed() * factor)));
        int g = Math.max(0, Math.min(255, Math.round(c.getGreen() * factor)));
        int b = Math.max(0, Math.min(255, Math.round(c.getBlue() * factor)));
        return new Color(r, g, b);
    }

    public static Border bordeSeccion(String titulo) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDE_SUAVE, 1), " " + titulo + " ");
        tb.setTitleFont(FUENTE_SUBTITULO);
        tb.setTitleColor(AZUL_OSCURO);
        return BorderFactory.createCompoundBorder(tb, BorderFactory.createEmptyBorder(5, 7, 7, 7));
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(27);
        tabla.setFont(FUENTE_NORMAL);
        tabla.setForeground(TEXTO_OSCURO);
        tabla.setBackground(Color.WHITE);
        tabla.setGridColor(new Color(226, 232, 240));
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(AZUL_OSCURO);
        tabla.setAutoCreateRowSorter(true);

        // Zebra striping y relleno comodo en celdas
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    lbl.setBackground((row % 2 == 0) ? Color.WHITE : FILA_ZEBRA);
                    lbl.setForeground(TEXTO_OSCURO);
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        };
        tabla.setDefaultRenderer(Object.class, cellRenderer);

        // Renderer explicito para el encabezado (evita texto invisible bajo Nimbus LAF)
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(AZUL_OSCURO);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font(FAMILIA_SANS, Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, AZUL_MEDIO),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
                return lbl;
            }
        };
        tabla.getTableHeader().setDefaultRenderer(headerRenderer);
        tabla.getTableHeader().setReorderingAllowed(false);
    }

    /** Aplica barras de desplazamiento modernas oscuras a un JScrollPane. */
    public static void estilizarScrollOscuro(JScrollPane scroll) {
        scroll.getViewport().setBackground(CONSOLA_FONDO);
        scroll.setBackground(CONSOLA_FONDO);
        scroll.getVerticalScrollBar().setUI(crearScrollBarUI(CONSOLA_FONDO, new Color(51, 65, 85), new Color(71, 85, 105)));
        scroll.getHorizontalScrollBar().setUI(crearScrollBarUI(CONSOLA_FONDO, new Color(51, 65, 85), new Color(71, 85, 105)));
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(9, 9));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(9, 9));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
    }

    private static BasicScrollBarUI crearScrollBarUI(final Color track, final Color thumb, final Color thumbHover) {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.trackColor = track;
                this.thumbColor = thumb;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return botonCero();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return botonCero();
            }

            private JButton botonCero() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                btn.setMinimumSize(new Dimension(0, 0));
                btn.setMaximumSize(new Dimension(0, 0));
                return btn;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(track);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isThumbRollover() ? thumbHover : thumb);
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                        Math.max(4, thumbBounds.width - 4), Math.max(4, thumbBounds.height - 4), 6, 6);
                g2.dispose();
            }
        };
    }

    public static void aplicarFondoClaro(JComponent c) {
        c.setBackground(FONDO_CLARO);
    }

    /** Captura la salida de System.out generada por metodos de consola (BFS, DFS, Prim, Floyd, etc.). */
    public static String capturarSalida(Runnable accion) {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            accion.run();
            ps.flush();
        } finally {
            System.setOut(original);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }
}
