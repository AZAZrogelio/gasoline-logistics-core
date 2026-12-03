package ypfb.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;
import ypfb.estructuras.NodoD;
import ypfb.grafo.Arista;
import ypfb.grafo.Grafo;
import ypfb.grafo.VerticeG;

/**
 * Lienzo cartografico 2D interactivo del mapa completo de Bolivia (9 departamentos)
 * con soporte de zoom (rueda del mouse o botones), arrastre (pan) y trazos claros
 * para carreteras, rutas optimas (A* y Dijkstra), Prim (MST), BFS/DFS y nodos criticos.
 */
public class MapaCanvas extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final double MIN_LAT = -23.15;
    private static final double MAX_LAT = -9.45;
    private static final double MIN_LON = -69.95;
    private static final double MAX_LON = -57.20;
    private static final double COS_LAT = Math.cos(Math.toRadians(-16.5));

    private static final double[][] CONTORNO_BOLIVIA = {
            {-10.95, -69.57}, {-11.00, -69.10}, {-11.02, -68.76}, {-10.65, -68.00},
            {-10.28, -67.30}, {-9.95, -66.50}, {-9.68, -65.44}, {-10.35, -65.38},
            {-10.82, -65.35}, {-11.75, -65.05}, {-12.48, -64.45}, {-13.12, -63.45},
            {-13.52, -61.90}, {-13.95, -60.50}, {-14.85, -60.25}, {-15.65, -59.30},
            {-16.25, -58.40}, {-16.95, -58.25}, {-17.75, -57.80}, {-18.96, -57.75},
            {-19.65, -57.95}, {-20.16, -58.17}, {-19.60, -59.45}, {-19.32, -60.05},
            {-20.05, -61.85}, {-22.24, -62.64}, {-22.02, -63.68}, {-22.73, -64.34},
            {-22.20, -64.95}, {-22.10, -65.60}, {-22.45, -66.35}, {-22.85, -67.18},
            {-22.30, -67.85}, {-21.65, -68.12}, {-20.90, -68.48}, {-19.50, -68.62},
            {-18.25, -69.05}, {-17.50, -69.47}, {-16.65, -69.05}, {-16.05, -69.25},
            {-15.45, -69.35}, {-14.60, -69.15}, {-13.60, -68.92}, {-12.50, -68.68},
            {-11.65, -69.05}
    };

    private static final double[][] LAGO_TITICACA = {
            {-15.45, -69.45}, {-15.60, -69.05}, {-15.95, -68.75}, {-16.25, -68.62},
            {-16.40, -68.82}, {-16.32, -69.15}, {-15.95, -69.48}
    };

    private static final double[][] SALAR_UYUNI = {
            {-19.95, -67.85}, {-19.85, -67.40}, {-20.05, -67.05}, {-20.42, -67.15},
            {-20.52, -67.62}, {-20.28, -67.95}
    };

    private static final double[][][] LIMITES_DEPARTAMENTOS = {
            {{-12.50, -68.68}, {-11.95, -67.50}, {-11.45, -66.65}, {-10.82, -65.35}},
            {{-14.60, -67.65}, {-13.55, -67.35}, {-12.30, -67.00}, {-11.45, -66.65}},
            {{-17.50, -69.47}, {-17.40, -68.10}, {-17.25, -67.15}, {-16.65, -66.60}, {-15.70, -66.95}, {-14.60, -67.65}},
            {{-15.70, -66.95}, {-16.05, -65.60}, {-16.25, -64.45}, {-15.40, -63.40}, {-14.85, -62.30}, {-13.52, -61.90}},
            {{-17.25, -67.15}, {-17.95, -66.65}, {-18.30, -65.65}, {-18.25, -64.65}, {-16.25, -64.45}},
            {{-19.50, -68.62}, {-19.25, -67.60}, {-18.95, -66.75}, {-17.95, -66.65}},
            {{-18.30, -65.65}, {-19.20, -65.40}, {-20.30, -65.35}, {-21.30, -65.25}, {-22.10, -65.60}},
            {{-18.25, -64.65}, {-19.10, -63.80}, {-20.15, -63.35}, {-20.55, -62.25}},
            {{-21.30, -65.25}, {-21.10, -64.15}, {-21.05, -62.40}}
    };

    private static final Object[][] NOMBRES_DEPARTAMENTOS = {
            {"PANDO", -11.35, -67.55},
            {"BENI", -13.45, -65.25},
            {"LA PAZ", -15.40, -68.25},
            {"ORURO", -18.55, -67.85},
            {"COCHABAMBA", -16.95, -65.55},
            {"SANTA CRUZ", -16.90, -61.10},
            {"POTOSI", -20.95, -67.00},
            {"CHUQUISACA", -19.85, -64.20},
            {"TARIJA", -21.85, -64.10}
    };

    private static final Color COLOR_ESTACION = new Color(13, 148, 136);

    private Grafo grafo;
    private List<VerticeG> rutaResaltada = new ArrayList<>();
    private Set<String> aristasEspeciales = new HashSet<>(); // MST (Prim) o arbol BFS/DFS
    private Color colorEspecial = TemaYPFB.AZUL_MST;
    private String tituloTrazoEspecial = "";
    private Set<Integer> nodosCriticos = new HashSet<>();
    private Map<Integer, Integer> ordenVisita = new HashMap<>();

    private int criterioEtiqueta = Grafo.DISTANCIA;
    private boolean mostrarPesos = false;
    private final Map<Integer, Point> posiciones = new HashMap<>();

    // Zoom y paneo interactivo
    private double zoom = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    private Point ultimoArrastre = null;

    // Parametros de proyeccion recalculados en cada paint
    private double escala = 1.0;
    private double offsetX = 0.0;
    private double offsetY = 0.0;

    public MapaCanvas(Grafo grafo) {
        this.grafo = grafo;
        setMinimumSize(new Dimension(320, 260));
        setPreferredSize(new Dimension(640, 560));
        setBackground(new Color(228, 238, 248));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ToolTipManager.sharedInstance().registerComponent(this);
        instalarEventosZoomYPan();
    }

    private void instalarEventosZoomYPan() {
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ultimoArrastre = e.getPoint();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                ultimoArrastre = null;
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (ultimoArrastre != null) {
                    panX += (e.getX() - ultimoArrastre.x);
                    panY += (e.getY() - ultimoArrastre.y);
                    ultimoArrastre = e.getPoint();
                    repaint();
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addMouseWheelListener(e -> {
            double factor = e.getWheelRotation() < 0 ? 1.15 : (1.0 / 1.15);
            aplicarZoom(factor);
        });
    }

    public void aplicarZoom(double factor) {
        zoom = Math.max(0.85, Math.min(3.5, zoom * factor));
        repaint();
    }

    public void resetearVista() {
        zoom = 1.0;
        panX = 0.0;
        panY = 0.0;
        repaint();
    }

    public void setGrafo(Grafo grafo) {
        boolean cambioReferencia = (this.grafo != grafo);
        this.grafo = grafo;
        if (cambioReferencia) {
            limpiarTrazos();
        } else {
            repaint();
        }
    }

    public void limpiarTrazos() {
        this.rutaResaltada = new ArrayList<>();
        this.aristasEspeciales = new HashSet<>();
        this.nodosCriticos = new HashSet<>();
        this.ordenVisita = new HashMap<>();
        this.tituloTrazoEspecial = "";
        repaint();
    }

    public void setRutaResaltada(List<VerticeG> ruta, int criterio) {
        limpiarTrazos();
        this.rutaResaltada = (ruta == null) ? new ArrayList<>() : new ArrayList<>(ruta);
        this.criterioEtiqueta = criterio;
        if (!this.rutaResaltada.isEmpty()) {
            this.tituloTrazoEspecial = "Ruta optima resaltada (" + this.rutaResaltada.size() + " nodos)";
        }
        repaint();
    }

    public void setRutaMultidestino(List<VerticeG> recorrido, int criterio, Map<Integer, Integer> paradas, String titulo) {
        limpiarTrazos();
        this.rutaResaltada = (recorrido == null) ? new ArrayList<>() : new ArrayList<>(recorrido);
        this.criterioEtiqueta = criterio;
        this.ordenVisita = (paradas == null) ? new HashMap<>() : new HashMap<>(paradas);
        this.tituloTrazoEspecial = (titulo == null) ? "Recorrido multidestino" : titulo;
        repaint();
    }

    public void setAristasEspeciales(Set<String> aristas, Color color, String titulo, Map<Integer, Integer> orden) {
        limpiarTrazos();
        this.aristasEspeciales = (aristas == null) ? new HashSet<>() : new HashSet<>(aristas);
        this.colorEspecial = color;
        this.tituloTrazoEspecial = titulo == null ? "" : titulo;
        this.ordenVisita = (orden == null) ? new HashMap<>() : new HashMap<>(orden);
        repaint();
    }

    public void setNodosCriticos(Set<Integer> criticos) {
        limpiarTrazos();
        this.nodosCriticos = (criticos == null) ? new HashSet<>() : new HashSet<>(criticos);
        this.tituloTrazoEspecial = "Nodos criticos resaltados (" + this.nodosCriticos.size() + ")";
        repaint();
    }

    public void setCriterioEtiqueta(int criterio) {
        this.criterioEtiqueta = criterio;
        repaint();
    }

    public void setMostrarPesos(boolean mostrarPesos) {
        this.mostrarPesos = mostrarPesos;
        repaint();
    }

    public static String claveArista(int idA, int idB) {
        return Math.min(idA, idB) + "-" + Math.max(idA, idB);
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (grafo == null) return null;
        for (int i = 0; i < grafo.nroVertices(); i++) {
            Point pt = posiciones.get(i);
            if (pt != null && pt.distance(e.getPoint()) <= 16) {
                VerticeG v = grafo.getVertice(i);
                return String.format("<html><b>%s</b> (%s)<br>Stock: %.0f / %.0f L<br>Carreteras activas: %d<br>Coord: %.2f, %.2f</html>",
                        v.getNombre(), v.getTipo(), v.getStock(), v.getCapacidad(),
                        grafo.grado(v), v.getLatitud(), v.getLongitud());
            }
        }
        return null;
    }

    private void actualizarProyeccion() {
        int padX = 36;
        int padTop = 34;
        int padBottom = 24;
        double w = Math.max(120, getWidth() - 2.0 * padX);
        double h = Math.max(120, getHeight() - padTop - padBottom);

        double geoW = (MAX_LON - MIN_LON) * COS_LAT;
        double geoH = (MAX_LAT - MIN_LAT);

        double baseEscala = Math.min(w / geoW, h / geoH);
        escala = baseEscala * zoom;
        double mapPxW = geoW * escala;
        double mapPxH = geoH * escala;
        offsetX = (getWidth() - mapPxW) / 2.0 + panX;
        offsetY = padTop + (h - mapPxH) / 2.0 + panY;
    }

    private Point proyectar(double lat, double lon) {
        int x = (int) Math.round(offsetX + (lon - MIN_LON) * COS_LAT * escala);
        int y = (int) Math.round(offsetY + (MAX_LAT - lat) * escala);
        return new Point(x, y);
    }

    private void calcularPosicionesVertices() {
        posiciones.clear();
        if (grafo == null) return;
        for (int i = 0; i < grafo.nroVertices(); i++) {
            VerticeG v = grafo.getVertice(i);
            Point pt = proyectar(v.getLatitud(), v.getLongitud());
            int px = pt.x;
            int py = pt.y;

            String nom = v.getNombre().toLowerCase();
            if (nom.contains("senkata")) {
                px -= 20;
                py += 14;
            } else if (nom.equals("la paz")) {
                px += 8;
                py -= 10;
            } else if (nom.contains("valle hermoso")) {
                px += 18;
                py += 15;
            } else if (nom.equals("cochabamba")) {
                px -= 8;
                py -= 9;
            } else if (nom.contains("palmasola")) {
                px += 18;
                py += 15;
            } else if (nom.equals("santa cruz")) {
                px -= 8;
                py -= 8;
            }

            posiciones.put(v.getId(), new Point(px, py));
        }
    }

    private Set<String> aristasDeRuta() {
        Set<String> set = new HashSet<>();
        for (int i = 0; i < rutaResaltada.size() - 1; i++) {
            set.add(claveArista(rutaResaltada.get(i).getId(), rutaResaltada.get(i + 1).getId()));
        }
        return set;
    }

    private Polygon crearPoligono(double[][] coords) {
        Polygon poly = new Polygon();
        for (double[] c : coords) {
            Point p = proyectar(c[0], c[1]);
            poly.addPoint(p.x, p.y);
        }
        return poly;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        actualizarProyeccion();
        dibujarFondoYGraticula(g2);
        dibujarMapaBolivia(g2);

        if (grafo == null || grafo.nroVertices() == 0) {
            g2.setColor(TemaYPFB.TEXTO_SUAVE);
            g2.drawString("Sin red vial cargada.", 20, 40);
            g2.dispose();
            return;
        }

        calcularPosicionesVertices();
        Set<String> aristasRuta = aristasDeRuta();

        dibujarAristas(g2, aristasRuta);
        dibujarFlechasRuta(g2);
        dibujarVertices(g2);
        dibujarCabeceraYBrujula(g2);

        g2.dispose();
    }

    private void dibujarFondoYGraticula(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, new Color(235, 243, 251), 0, getHeight(), new Color(224, 234, 246)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(206, 219, 234, 150));
        g2.setStroke(new BasicStroke(1f));
        for (int lon = -69; lon <= -58; lon += 2) {
            Point pTop = proyectar(MAX_LAT, lon);
            Point pBot = proyectar(MIN_LAT, lon);
            g2.drawLine(pTop.x, 26, pBot.x, getHeight() - 8);
        }
        for (int lat = -10; lat >= -22; lat -= 2) {
            Point pIzq = proyectar(lat, MIN_LON);
            Point pDer = proyectar(lat, MAX_LON);
            g2.drawLine(8, pIzq.y, getWidth() - 8, pDer.y);
        }
    }

    private void dibujarMapaBolivia(Graphics2D g2) {
        Polygon bolivia = crearPoligono(CONTORNO_BOLIVIA);

        g2.translate(4, 5);
        g2.setColor(new Color(15, 41, 66, 30));
        g2.fillPolygon(bolivia);
        g2.translate(-4, -5);

        g2.setPaint(new GradientPaint(0, 40, new Color(236, 246, 232), 0, getHeight(), new Color(248, 244, 230)));
        g2.fillPolygon(bolivia);

        g2.setClip(bolivia);
        g2.setColor(new Color(148, 163, 184, 130));
        g2.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{4f, 4f}, 0));
        for (double[][] linea : LIMITES_DEPARTAMENTOS) {
            Path2D path = new Path2D.Double();
            for (int i = 0; i < linea.length; i++) {
                Point p = proyectar(linea[i][0], linea[i][1]);
                if (i == 0) path.moveTo(p.x, p.y);
                else path.lineTo(p.x, p.y);
            }
            g2.draw(path);
        }

        Polygon salar = crearPoligono(SALAR_UYUNI);
        g2.setColor(new Color(224, 242, 254, 220));
        g2.fillPolygon(salar);
        g2.setColor(new Color(125, 211, 252));
        g2.setStroke(new BasicStroke(1f));
        g2.drawPolygon(salar);

        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(new Color(100, 116, 139, 115));
        FontMetrics fm = g2.getFontMetrics();
        for (Object[] dep : NOMBRES_DEPARTAMENTOS) {
            String nom = (String) dep[0];
            Point p = proyectar((Double) dep[1], (Double) dep[2]);
            g2.drawString(nom, p.x - fm.stringWidth(nom) / 2, p.y);
        }
        g2.setClip(null);

        Polygon lago = crearPoligono(LAGO_TITICACA);
        g2.setColor(new Color(147, 197, 253));
        g2.fillPolygon(lago);
        g2.setColor(new Color(59, 130, 246));
        g2.setStroke(new BasicStroke(1.1f));
        g2.drawPolygon(lago);

        g2.setColor(new Color(51, 65, 85));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawPolygon(bolivia);

        g2.setFont(new Font("SansSerif", Font.ITALIC, 10));
        g2.setColor(new Color(100, 116, 139, 155));
        dibujarTextoGeo(g2, "BRASIL", -13.0, -59.5);
        dibujarTextoGeo(g2, "PERU", -13.8, -69.55);
        dibujarTextoGeo(g2, "CHILE", -20.5, -69.35);
        dibujarTextoGeo(g2, "ARGENTINA", -22.85, -65.2);
        dibujarTextoGeo(g2, "PARAGUAY", -21.2, -59.8);
    }

    private void dibujarTextoGeo(Graphics2D g2, String texto, double lat, double lon) {
        Point p = proyectar(lat, lon);
        FontMetrics fm = g2.getFontMetrics();
        int x = Math.max(8, Math.min(getWidth() - fm.stringWidth(texto) - 8, p.x - fm.stringWidth(texto) / 2));
        int y = Math.max(36, Math.min(getHeight() - 8, p.y));
        g2.drawString(texto, x, y);
    }

    private void dibujarAristas(Graphics2D g2, Set<String> aristasRuta) {
        Stroke casingStroke = new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke normalStroke = new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke haloStroke = new BasicStroke(7.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke rutaStroke = new BasicStroke(4.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke bloqueadaStroke = new BasicStroke(2.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                0, new float[]{7f, 4f}, 0);

        // Pasada 1: carreteras normales y bloqueadas (debajo de resaltadas)
        for (int i = 0; i < grafo.nroVertices(); i++) {
            VerticeG u = grafo.getVertice(i);
            Point pu = posiciones.get(u.getId());
            if (pu == null) continue;

            for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                VerticeG v = a.getDestino();
                if (u.getId() >= v.getId()) continue;
                Point pv = posiciones.get(v.getId());
                if (pv == null) continue;

                String key = claveArista(u.getId(), v.getId());
                boolean destacada = aristasRuta.contains(key) || aristasEspeciales.contains(key);
                if (destacada && a.isHabilitada()) continue;

                if (!a.isHabilitada()) {
                    g2.setStroke(bloqueadaStroke);
                    g2.setColor(TemaYPFB.ROJO_ALERTA);
                    g2.drawLine(pu.x, pu.y, pv.x, pv.y);
                    int mx = (pu.x + pv.x) / 2;
                    int my = (pu.y + pv.y) / 2;
                    g2.fillOval(mx - 8, my - 8, 16, 16);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                    g2.drawString("X", mx - 3, my + 4);
                } else {
                    // Casing blanco suave + trazo azul pizarra nitido
                    g2.setStroke(casingStroke);
                    g2.setColor(new Color(255, 255, 255, 165));
                    g2.drawLine(pu.x, pu.y, pv.x, pv.y);

                    g2.setStroke(normalStroke);
                    g2.setColor(new Color(51, 65, 85, 205));
                    g2.drawLine(pu.x, pu.y, pv.x, pv.y);

                    if (mostrarPesos && pu.distance(pv) > 48) {
                        dibujarEtiquetaPeso(g2, a, pu, pv, false, new Color(51, 65, 85));
                    }
                }
            }
        }

        // Pasada 2: trazos destacados (Ruta optima, Prim MST o arbol BFS/DFS) siempre por encima
        for (int i = 0; i < grafo.nroVertices(); i++) {
            VerticeG u = grafo.getVertice(i);
            Point pu = posiciones.get(u.getId());
            if (pu == null) continue;

            for (NodoD q = u.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                VerticeG v = a.getDestino();
                if (u.getId() >= v.getId() || !a.isHabilitada()) continue;
                Point pv = posiciones.get(v.getId());
                if (pv == null) continue;

                String key = claveArista(u.getId(), v.getId());
                boolean enRuta = aristasRuta.contains(key);
                boolean enEsp = aristasEspeciales.contains(key);
                if (!enRuta && !enEsp) continue;

                Color colorLinea = enRuta ? TemaYPFB.VERDE_OK : colorEspecial;
                g2.setStroke(haloStroke);
                g2.setColor(new Color(colorLinea.getRed(), colorLinea.getGreen(), colorLinea.getBlue(), 65));
                g2.drawLine(pu.x, pu.y, pv.x, pv.y);

                g2.setStroke(rutaStroke);
                g2.setColor(colorLinea);
                g2.drawLine(pu.x, pu.y, pv.x, pv.y);

                dibujarEtiquetaPeso(g2, a, pu, pv, true, colorLinea.darker());
            }
        }
    }

    private void dibujarEtiquetaPeso(Graphics2D g2, Arista a, Point pu, Point pv, boolean destacada, Color colorTxt) {
        int mx = (pu.x + pv.x) / 2;
        int my = (pu.y + pv.y) / 2;
        String etiqueta = (criterioEtiqueta == Grafo.TIEMPO)
                ? String.format("%.1fh", a.getTiempo())
                : String.format("%.0f%s", a.getPeso(criterioEtiqueta), Grafo.unidad(criterioEtiqueta));
        g2.setFont(new Font("SansSerif", destacada ? Font.BOLD : Font.PLAIN, destacada ? 10 : 9));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(etiqueta);
        int th = fm.getAscent();
        g2.setColor(destacada ? new Color(240, 253, 244, 245) : new Color(255, 255, 255, 225));
        g2.fillRoundRect(mx - tw / 2 - 3, my - th / 2 - 2, tw + 6, th + 3, 5, 5);
        g2.setColor(destacada ? colorTxt : new Color(148, 163, 184));
        g2.setStroke(new BasicStroke(0.9f));
        g2.drawRoundRect(mx - tw / 2 - 3, my - th / 2 - 2, tw + 6, th + 3, 5, 5);
        g2.setColor(colorTxt);
        g2.drawString(etiqueta, mx - tw / 2, my + th / 2 - 1);
    }

    private void dibujarFlechasRuta(Graphics2D g2) {
        if (rutaResaltada.size() < 2) return;
        g2.setStroke(new BasicStroke(2.4f));
        g2.setColor(TemaYPFB.VERDE_OK.darker());
        for (int i = 0; i < rutaResaltada.size() - 1; i++) {
            Point p1 = posiciones.get(rutaResaltada.get(i).getId());
            Point p2 = posiciones.get(rutaResaltada.get(i + 1).getId());
            if (p1 != null && p2 != null) {
                double angle = Math.atan2(p2.y - p1.y, p2.x - p1.x);
                double len = p1.distance(p2);
                if (len < 24) continue;
                double ratio = (len - 15) / len;
                int tx = (int) Math.round(p1.x + (p2.x - p1.x) * ratio);
                int ty = (int) Math.round(p1.y + (p2.y - p1.y) * ratio);
                int arrowSize = 8;
                g2.drawLine(tx, ty,
                        (int) Math.round(tx - arrowSize * Math.cos(angle - Math.PI / 6)),
                        (int) Math.round(ty - arrowSize * Math.sin(angle - Math.PI / 6)));
                g2.drawLine(tx, ty,
                        (int) Math.round(tx - arrowSize * Math.cos(angle + Math.PI / 6)),
                        (int) Math.round(ty - arrowSize * Math.sin(angle + Math.PI / 6)));
            }
        }
    }

    private void dibujarVertices(Graphics2D g2) {
        Set<Integer> idsRuta = new HashSet<>();
        for (VerticeG v : rutaResaltada) idsRuta.add(v.getId());

        for (int i = 0; i < grafo.nroVertices(); i++) {
            VerticeG v = grafo.getVertice(i);
            Point pt = posiciones.get(v.getId());
            if (pt == null) continue;

            boolean esPlanta = "PLANTA".equalsIgnoreCase(v.getTipo());
            boolean esEstacion = "ESTACION".equalsIgnoreCase(v.getTipo());
            boolean enRuta = idsRuta.contains(v.getId());
            boolean esCritico = nodosCriticos.contains(v.getId());
            int r = esPlanta ? 10 : 9;

            // Halo rojo para nodos criticos (puntos de articulacion)
            if (esCritico) {
                g2.setColor(new Color(220, 38, 38, 65));
                g2.fillOval(pt.x - r - 8, pt.y - r - 8, (r + 8) * 2, (r + 8) * 2);
                g2.setColor(TemaYPFB.ROJO_ALERTA);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(pt.x - r - 6, pt.y - r - 6, (r + 6) * 2, (r + 6) * 2);
            }

            // Sombra
            g2.setColor(new Color(15, 23, 42, 42));
            if (esPlanta) {
                g2.fillRoundRect(pt.x - r + 2, pt.y - r + 2, r * 2, r * 2, 5, 5);
            } else if (esEstacion) {
                g2.fillPolygon(crearDiamante(pt.x + 2, pt.y + 2, r + 2));
            } else {
                g2.fillOval(pt.x - r + 2, pt.y - r + 2, r * 2, r * 2);
            }

            // Relleno
            Color relleno = esPlanta ? TemaYPFB.AMARILLO_YPFB : (esEstacion ? COLOR_ESTACION : TemaYPFB.AZUL_MEDIO);
            if (enRuta && !esPlanta) relleno = TemaYPFB.VERDE_OK;
            g2.setColor(relleno);
            if (esPlanta) {
                g2.fillRoundRect(pt.x - r, pt.y - r, r * 2, r * 2, 5, 5);
            } else if (esEstacion) {
                g2.fillPolygon(crearDiamante(pt.x, pt.y, r + 2));
            } else {
                g2.fillOval(pt.x - r, pt.y - r, r * 2, r * 2);
            }

            // Borde
            g2.setStroke(new BasicStroke(enRuta ? 2.6f : 1.7f));
            g2.setColor(enRuta ? TemaYPFB.VERDE_OK.darker() : TemaYPFB.AZUL_OSCURO);
            if (esPlanta) {
                g2.drawRoundRect(pt.x - r, pt.y - r, r * 2, r * 2, 5, 5);
            } else if (esEstacion) {
                g2.drawPolygon(crearDiamante(pt.x, pt.y, r + 2));
            } else {
                g2.drawOval(pt.x - r, pt.y - r, r * 2, r * 2);
            }

            // Inicial o numero de orden de visita (BFS/DFS)
            Integer ord = ordenVisita.get(v.getId());
            String txtCentro = (ord != null) ? String.valueOf(ord) : (esPlanta ? "P" : (esEstacion ? "E" : "C"));
            g2.setColor(esPlanta ? TemaYPFB.AZUL_OSCURO : Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, ord != null && ord >= 10 ? 8 : 9));
            FontMetrics fmC = g2.getFontMetrics();
            g2.drawString(txtCentro, pt.x - fmC.stringWidth(txtCentro) / 2, pt.y + 3);

            // Etiqueta del nodo sin solapamientos
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            String nombre = v.getNombre();
            int nw = fm.stringWidth(nombre);
            int labelX = pt.x - nw / 2;
            int labelY = esPlanta ? pt.y + r + 13 : pt.y - r - 6;

            String low = nombre.toLowerCase();
            if (low.contains("senkata")) {
                labelX = pt.x - nw - 9;
                labelY = pt.y + 4;
            } else if (low.contains("valle hermoso")) {
                labelX = pt.x + 13;
                labelY = pt.y + 5;
            } else if (low.contains("palmasola")) {
                labelX = pt.x + 13;
                labelY = pt.y + 5;
            } else if (low.equals("potosi")) {
                labelX = pt.x - nw - 11;
                labelY = pt.y + 4;
            } else if (low.equals("oruro")) {
                labelX = pt.x - nw - 11;
                labelY = pt.y + 4;
            } else if (low.equals("sucre")) {
                labelX = pt.x + 11;
                labelY = pt.y - 2;
            } else if (low.contains("yacuiba")) {
                labelX = pt.x + 13;
                labelY = pt.y + 6;
            } else if (low.contains("tarija")) {
                labelX = pt.x - nw - 11;
                labelY = pt.y + 4;
            } else if (low.contains("puerto suarez")) {
                labelX = pt.x - nw - 11;
                labelY = pt.y - 4;
            } else if (low.contains("villamontes")) {
                labelX = pt.x + 13;
                labelY = pt.y + 4;
            } else if (low.contains("camiri")) {
                labelX = pt.x + 13;
                labelY = pt.y + 4;
            } else if (low.equals("uyuni")) {
                labelX = pt.x - nw - 12;
                labelY = pt.y + 4;
            }

            // Evitar que las etiquetas se corten en los bordes del lienzo
            labelX = Math.max(6, Math.min(getWidth() - nw - 6, labelX));
            labelY = Math.max(36, Math.min(getHeight() - 28, labelY));

            g2.setColor(new Color(255, 255, 255, 228));
            g2.fillRoundRect(labelX - 3, labelY - 9, nw + 6, 12, 4, 4);
            g2.setColor(TemaYPFB.TEXTO_OSCURO);
            g2.drawString(nombre, labelX, labelY);

            // Mini barra de stock
            if (v.getCapacidad() > 0) {
                double pct = Math.max(0, Math.min(1, v.getStock() / v.getCapacidad()));
                int bw = 24;
                int bh = 3;
                int bx = pt.x - bw / 2;
                int by = pt.y + r + 3;
                g2.setColor(new Color(203, 213, 225));
                g2.fillRect(bx, by, bw, bh);
                g2.setColor(pct < 0.25 ? TemaYPFB.ROJO_ALERTA : (pct < 0.5 ? TemaYPFB.NARANJA_AVISO : TemaYPFB.VERDE_OK));
                g2.fillRect(bx, by, (int) Math.round(bw * pct), bh);
            }
        }
    }

    private Polygon crearDiamante(int cx, int cy, int r) {
        return new Polygon(
                new int[]{cx, cx + r, cx, cx - r},
                new int[]{cy - r, cy, cy + r, cy},
                4);
    }

    private void dibujarCabeceraYBrujula(Graphics2D g2) {
        String tit = "Mapa Nacional de Bolivia (" + grafo.nroVertices() + " nodos, " + grafo.nroAristas() + " carreteras)";
        if (!tituloTrazoEspecial.isEmpty()) {
            tit += "  —  " + tituloTrazoEspecial;
        }
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int maxAnchoTit = Math.max(120, getWidth() - 68);
        while (tit.length() > 16 && fm.stringWidth(tit) + 14 > maxAnchoTit) {
            tit = tit.substring(0, tit.length() - 4) + "...";
        }
        g2.setColor(new Color(255, 255, 255, 225));
        g2.fillRoundRect(8, 5, fm.stringWidth(tit) + 14, 20, 6, 6);
        g2.setColor(TemaYPFB.AZUL_OSCURO);
        g2.drawString(tit, 15, 19);

        // Ayuda de zoom/arrastre abajo a la izquierda
        String hint = String.format("Zoom: %d%% | Rueda: acercar/alejar | Arrastrar: mover mapa", (int) Math.round(zoom * 100));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fmH = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, 200));
        g2.fillRoundRect(8, getHeight() - 22, fmH.stringWidth(hint) + 12, 17, 5, 5);
        g2.setColor(TemaYPFB.TEXTO_SUAVE);
        g2.drawString(hint, 14, getHeight() - 10);

        // Rosa de los vientos (Norte)
        int cx = getWidth() - 28;
        int cy = 34;
        g2.setColor(new Color(255, 255, 255, 215));
        g2.fillOval(cx - 15, cy - 15, 30, 30);
        g2.setColor(TemaYPFB.AZUL_OSCURO);
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawOval(cx - 15, cy - 15, 30, 30);
        g2.fillPolygon(new int[]{cx, cx - 4, cx + 4}, new int[]{cy - 10, cy + 2, cy + 2}, 3);
        g2.setColor(TemaYPFB.ROJO_ALERTA);
        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        g2.drawString("N", cx - 3, cy + 12);
    }
}
