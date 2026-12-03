package ypfb.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.Pila;
import ypfb.grafo.Arista;
import ypfb.grafo.Grafo;
import ypfb.grafo.ResultadoAnalisisGrafo;
import ypfb.grafo.ResultadoMultidestino;
import ypfb.grafo.ResultadoRuta;
import ypfb.grafo.VerticeG;
import ypfb.servicio.SistemaYPFB;

/**
 * Pestana de visualizacion del mapa vial de Bolivia (altura completa a la izquierda)
 * + panel de controles con scroll y ConsolaVisual moderna a la derecha.
 * Incluye Dijkstra con ColaPrioridad, A*, comparativa por criterios, planificacion
 * multidestino (Vecino Mas Cercano + Dijkstra), cortes con recalculo automatico,
 * generador de escenarios con semilla reproducible, Prim, Kruskal, BFS/DFS, Floyd y centralidades.
 */
public class PanelMapaGrafo extends JPanel {
    private static final long serialVersionUID = 1L;

    private SistemaYPFB sys;
    private final Runnable onCambio;

    private final MapaCanvas canvas;
    private final JComboBox<String> cbOrigen = new JComboBox<>();
    private final JComboBox<String> cbDestino = new JComboBox<>();
    private final JComboBox<String> cbCriterio = new JComboBox<>(new String[]{
            "Distancia (km)", "Tiempo (h)", "Costo (Bs)"
    });
    private final JComboBox<String> cbAlgoritmo = new JComboBox<>(new String[]{
            "Dijkstra (Cola Prioridad)",
            "A* (Heuristico)",
            "Dijkstra (Clasico)",
            "Comparar Algoritmos",
            "Comparar Dist / Tiempo / Costo"
    });

    private final JTextField txtDestinosMulti = new JTextField("Oruro, Cochabamba, Sucre, Tarija");
    private final JTextField txtSemilla = new JTextField("2026", 5);
    private final JCheckBox chkCorteSemilla = new JCheckBox("Evento corte", true);

    private final JComboBox<String> cbCorteA = new JComboBox<>();
    private final JComboBox<String> cbCorteB = new JComboBox<>();
    private boolean actualizandoCombosCorte = false;

    private final ConsolaVisual consola = new ConsolaVisual("Consola Grafo");

    public PanelMapaGrafo(SistemaYPFB sys, Runnable onCambio) {
        this.sys = sys;
        this.onCambio = onCambio;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        TemaYPFB.aplicarFondoClaro(this);

        this.canvas = new MapaCanvas(sys.mapa().getGrafo());

        // IZQUIERDA (altura completa): Mapa interactivo + barra de leyenda y zoom
        JPanel panelMapa = new JPanel(new BorderLayout(4, 4));
        panelMapa.setBackground(TemaYPFB.PANEL_BLANCO);
        panelMapa.setBorder(TemaYPFB.bordeSeccion("Mapa Interactivo de Bolivia (Red Vial YPFB)"));
        panelMapa.setMinimumSize(new Dimension(380, 300));
        panelMapa.add(canvas, BorderLayout.CENTER);
        panelMapa.add(crearBarraInferiorMapa(), BorderLayout.SOUTH);

        // DERECHA ARRIBA: Controles dentro de JScrollPane
        JPanel panelControles = new JPanel(new GridBagLayout());
        panelControles.setBackground(TemaYPFB.FONDO_CLARO);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;
        gc.insets = new Insets(0, 0, 6, 0);

        gc.gridy = 0;
        panelControles.add(crearPanelRutas(), gc);
        gc.gridy = 1;
        panelControles.add(crearPanelMultidestinoYEscenario(), gc);
        gc.gridy = 2;
        panelControles.add(crearPanelCortes(), gc);
        gc.gridy = 3;
        panelControles.add(crearPanelAnalisis(), gc);
        gc.gridy = 4;
        gc.weighty = 1.0;
        JPanel relleno = new JPanel();
        relleno.setOpaque(false);
        panelControles.add(relleno, gc);

        JScrollPane scrollControles = new JScrollPane(panelControles);
        scrollControles.setBorder(null);
        scrollControles.getVerticalScrollBar().setUnitIncrement(16);
        scrollControles.setMinimumSize(new Dimension(280, 180));
        scrollControles.setPreferredSize(new Dimension(450, 360));

        // DERECHA ABAJO: ConsolaVisual estilizada y siempre visible
        consola.setPreferredSize(new Dimension(450, 320));
        mostrarBienvenidaConsola();

        JSplitPane splitDerecho = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollControles, consola);
        splitDerecho.setResizeWeight(0.50);
        splitDerecho.setContinuousLayout(true);
        splitDerecho.setOneTouchExpandable(true);
        splitDerecho.setBorder(null);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelMapa, splitDerecho);
        splitPrincipal.setResizeWeight(0.54);
        splitPrincipal.setContinuousLayout(true);
        splitPrincipal.setOneTouchExpandable(true);
        splitPrincipal.setBorder(null);

        add(splitPrincipal, BorderLayout.CENTER);
        refrescar(sys);
    }

    private void mostrarBienvenidaConsola() {
        consola.mostrarBienvenida(new String[]{
                "Elija Origen/Destino y presione 'Calcular Ruta' (Dijkstra ColaPrioridad, A* o Comparar).",
                "Planifique entregas a varios destinos con la heuristica Vecino Mas Cercano + Dijkstra.",
                "Simule cortes viales con recalculo automatico o genere escenarios con semilla reproducible.",
                "Ejecute BFS, DFS, Prim MST, Kruskal MST, Floyd, Criticos y Centralidades."
        });
    }

    private JPanel crearBarraInferiorMapa() {
        JPanel barra = new JPanel(new BorderLayout(4, 2));
        barra.setBackground(TemaYPFB.PANEL_BLANCO);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leyenda.setBackground(TemaYPFB.PANEL_BLANCO);
        leyenda.add(crearItemLeyenda(TemaYPFB.AMARILLO_YPFB, "Planta [P]"));
        leyenda.add(crearItemLeyenda(TemaYPFB.AZUL_MEDIO, "Capital [C]"));
        leyenda.add(crearItemLeyenda(new Color(13, 148, 136), "Estacion [E]"));
        leyenda.add(crearItemLeyenda(TemaYPFB.VERDE_OK, "Ruta"));
        leyenda.add(crearItemLeyenda(TemaYPFB.ROJO_ALERTA, "Corte"));

        JPanel controlesMapa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        controlesMapa.setBackground(TemaYPFB.PANEL_BLANCO);

        JCheckBox chkPesos = new JCheckBox("Pesos", false);
        chkPesos.setBackground(TemaYPFB.PANEL_BLANCO);
        chkPesos.setFont(TemaYPFB.FUENTE_PEQUENA);
        chkPesos.addActionListener(e -> canvas.setMostrarPesos(chkPesos.isSelected()));

        JButton btnMas = TemaYPFB.crearBotonCompacto("+", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnMenos = TemaYPFB.crearBotonCompacto("-", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnReset = TemaYPFB.crearBotonCompacto("100%", TemaYPFB.TEXTO_SUAVE, Color.WHITE);

        btnMas.addActionListener(e -> canvas.aplicarZoom(1.2));
        btnMenos.addActionListener(e -> canvas.aplicarZoom(1.0 / 1.2));
        btnReset.addActionListener(e -> canvas.resetearVista());

        controlesMapa.add(chkPesos);
        controlesMapa.add(btnMenos);
        controlesMapa.add(btnReset);
        controlesMapa.add(btnMas);

        barra.add(leyenda, BorderLayout.WEST);
        barra.add(controlesMapa, BorderLayout.EAST);
        return barra;
    }

    private JLabel crearItemLeyenda(Color color, String texto) {
        JLabel l = new JLabel(" " + texto);
        l.setFont(TemaYPFB.FUENTE_PEQUENA);
        l.setForeground(TemaYPFB.TEXTO_OSCURO);
        l.setBorder(BorderFactory.createMatteBorder(0, 10, 0, 0, color));
        return l;
    }

    private JPanel crearPanelRutas() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("Consulta y Comparacion de Ruta Optima"));

        cbOrigen.setPrototypeDisplayValue("Puerto Suarez");
        cbDestino.setPrototypeDisplayValue("Puerto Suarez");

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; p.add(new JLabel("Origen:"), c);
        c.gridx = 1; c.weightx = 0.5; p.add(cbOrigen, c);
        c.gridx = 2; c.weightx = 0; p.add(new JLabel("Destino:"), c);
        c.gridx = 3; c.weightx = 0.5; p.add(cbDestino, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; p.add(new JLabel("Criterio:"), c);
        c.gridx = 1; c.weightx = 0.45; p.add(cbCriterio, c);
        c.gridx = 2; c.weightx = 0; p.add(new JLabel("Modo:"), c);
        c.gridx = 3; c.weightx = 0.55; p.add(cbAlgoritmo, c);

        JPanel botones = new JPanel(new GridLayout(1, 2, 6, 0));
        botones.setOpaque(false);
        JButton btnCalcular = TemaYPFB.crearBoton("Calcular Ruta", TemaYPFB.AZUL_MEDIO, Color.WHITE);
        JButton btnLimpiar = TemaYPFB.crearBoton("Limpiar Trazos", TemaYPFB.TEXTO_SUAVE, Color.WHITE);

        btnCalcular.addActionListener(e -> calcularRuta());
        btnLimpiar.addActionListener(e -> {
            canvas.limpiarTrazos();
            mostrarBienvenidaConsola();
        });
        cbCriterio.addActionListener(e -> canvas.setCriterioEtiqueta(obtenerCriterio()));

        botones.add(btnCalcular);
        botones.add(btnLimpiar);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 4; c.insets = new Insets(5, 3, 2, 3);
        p.add(botones, c);
        return p;
    }

    private JPanel crearPanelMultidestinoYEscenario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("Multidestino (Vecino + Dijkstra) y Escenario con Semilla"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        JButton btnElegirDest = TemaYPFB.crearBotonCompacto("Elegir...", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        btnElegirDest.addActionListener(e -> dialogoSeleccionDestinos());

        c.gridx = 0; c.gridy = 0; c.weightx = 0; p.add(new JLabel("Destinos:"), c);
        c.gridx = 1; c.weightx = 1.0; p.add(txtDestinosMulti, c);
        c.gridx = 2; c.weightx = 0; p.add(btnElegirDest, c);

        JButton btnMulti = TemaYPFB.crearBoton("Planificar Entregas Multidestino", TemaYPFB.VERDE_OK, Color.WHITE);
        btnMulti.addActionListener(e -> ejecutarMultidestino());
        c.gridx = 0; c.gridy = 1; c.gridwidth = 3;
        p.add(btnMulti, c);

        // Fila de escenario reproducible por semilla
        JPanel filaSemilla = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        filaSemilla.setBackground(TemaYPFB.PANEL_BLANCO);
        chkCorteSemilla.setBackground(TemaYPFB.PANEL_BLANCO);
        chkCorteSemilla.setFont(TemaYPFB.FUENTE_PEQUENA);

        JButton btnEscenario = TemaYPFB.crearBotonCompacto("Simular Trafico/Demanda", TemaYPFB.NARANJA_AVISO, Color.WHITE);
        JButton btnBase = TemaYPFB.crearBotonCompacto("Restaurar Base", TemaYPFB.TEXTO_SUAVE, Color.WHITE);

        btnEscenario.addActionListener(e -> ejecutarEscenarioSemilla());
        btnBase.addActionListener(e -> restaurarEscenarioBase());

        filaSemilla.add(new JLabel("Semilla:"));
        filaSemilla.add(txtSemilla);
        filaSemilla.add(chkCorteSemilla);
        filaSemilla.add(btnEscenario);
        filaSemilla.add(btnBase);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 3;
        p.add(filaSemilla, c);
        return p;
    }

    private JPanel crearPanelCortes() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("Simulacion de Cortes Viales (Recalculo Automatico)"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 3, 2, 3);
        c.fill = GridBagConstraints.HORIZONTAL;

        cbCorteA.addActionListener(e -> {
            if (!actualizandoCombosCorte) {
                actualizarVecinosCorte(null);
            }
        });

        c.gridx = 0; c.gridy = 0; c.weightx = 0; p.add(new JLabel("Nodo A:"), c);
        c.gridx = 1; c.weightx = 0.48; p.add(cbCorteA, c);
        c.gridx = 2; c.weightx = 0; p.add(new JLabel("Tramo B:"), c);
        c.gridx = 3; c.weightx = 0.52; p.add(cbCorteB, c);

        JPanel botones = new JPanel(new GridLayout(1, 2, 6, 0));
        botones.setOpaque(false);
        JButton btnBloquear = TemaYPFB.crearBoton("Bloquear y Recalcular", TemaYPFB.ROJO_ALERTA, Color.WHITE);
        JButton btnHabilitar = TemaYPFB.crearBoton("Habilitar y Recalcular", TemaYPFB.VERDE_OK, Color.WHITE);

        btnBloquear.addActionListener(e -> cambiarEstadoCarretera(false));
        btnHabilitar.addActionListener(e -> cambiarEstadoCarretera(true));

        botones.add(btnBloquear);
        botones.add(btnHabilitar);

        c.gridx = 0; c.gridy = 1; c.gridwidth = 4; c.insets = new Insets(5, 3, 2, 3);
        p.add(botones, c);
        return p;
    }

    private JPanel crearPanelAnalisis() {
        JPanel p = new JPanel(new GridLayout(2, 4, 5, 5));
        p.setBackground(TemaYPFB.PANEL_BLANCO);
        p.setBorder(TemaYPFB.bordeSeccion("Algoritmos de Analisis del Grafo"));

        JButton btnBfs = TemaYPFB.crearBotonCompacto("BFS", TemaYPFB.MORADO_TRAZO, Color.WHITE);
        JButton btnDfs = TemaYPFB.crearBotonCompacto("DFS", TemaYPFB.MORADO_TRAZO, Color.WHITE);
        JButton btnPrim = TemaYPFB.crearBotonCompacto("Prim MST", TemaYPFB.AZUL_MST, Color.WHITE);
        JButton btnKruskal = TemaYPFB.crearBotonCompacto("Kruskal MST", TemaYPFB.AZUL_MST, Color.WHITE);
        JButton btnCriticos = TemaYPFB.crearBotonCompacto("Criticos", TemaYPFB.ROJO_ALERTA, Color.WHITE);
        JButton btnFloyd = TemaYPFB.crearBotonCompacto("Floyd", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnGrados = TemaYPFB.crearBotonCompacto("Centralidad", TemaYPFB.AZUL_OSCURO, Color.WHITE);
        JButton btnHistRutas = TemaYPFB.crearBotonCompacto("Historial", TemaYPFB.AZUL_MEDIO, Color.WHITE);

        btnBfs.addActionListener(e -> ejecutarRecorridoConTrazo(true));
        btnDfs.addActionListener(e -> ejecutarRecorridoConTrazo(false));
        btnPrim.addActionListener(e -> ejecutarPrimConTrazo());
        btnKruskal.addActionListener(e -> ejecutarKruskalConTrazo());
        btnCriticos.addActionListener(e -> ejecutarNodosCriticosConTrazo());
        btnFloyd.addActionListener(e -> ejecutarFloyd());
        btnGrados.addActionListener(e -> ejecutarGradosYRed());
        btnHistRutas.addActionListener(e -> mostrarHistorialRutasEnConsola());

        p.add(btnBfs);
        p.add(btnDfs);
        p.add(btnPrim);
        p.add(btnKruskal);
        p.add(btnCriticos);
        p.add(btnFloyd);
        p.add(btnGrados);
        p.add(btnHistRutas);
        return p;
    }

    private void dialogoSeleccionDestinos() {
        Grafo g = sys.mapa().getGrafo();
        String origenActual = (String) cbOrigen.getSelectedItem();
        Set<String> previos = new HashSet<>();
        for (String p : txtDestinosMulti.getText().split(",")) {
            if (!p.trim().isEmpty()) previos.add(p.trim().toLowerCase());
        }

        JPanel listaPanel = new JPanel();
        listaPanel.setLayout(new BoxLayout(listaPanel, BoxLayout.Y_AXIS));
        List<JCheckBox> checks = new ArrayList<>();
        for (int i = 0; i < g.nroVertices(); i++) {
            VerticeG v = g.getVertice(i);
            if (origenActual != null && v.getNombre().equalsIgnoreCase(origenActual)) continue;
            JCheckBox chk = new JCheckBox(v.getNombre() + " (" + v.getTipo() + ")",
                    previos.contains(v.getNombre().toLowerCase()));
            checks.add(chk);
            listaPanel.add(chk);
        }
        JScrollPane sp = new JScrollPane(listaPanel);
        sp.setPreferredSize(new Dimension(320, 320));
        if (JOptionPane.showConfirmDialog(this, sp, "Seleccionar Destinos para Entrega Multiple",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            StringBuilder sb = new StringBuilder();
            for (JCheckBox chk : checks) {
                if (chk.isSelected()) {
                    String txt = chk.getText();
                    String nom = txt.substring(0, txt.lastIndexOf(" (")).trim();
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(nom);
                }
            }
            txtDestinosMulti.setText(sb.toString());
        }
    }

    private void ejecutarMultidestino() {
        String origen = (String) cbOrigen.getSelectedItem();
        if (origen == null) return;
        int crit = obtenerCriterio();

        ListaDoble destinos = new ListaDoble();
        for (String parte : txtDestinosMulti.getText().split(",")) {
            if (!parte.trim().isEmpty()) {
                destinos.adiFin(parte.trim());
            }
        }
        ResultadoMultidestino rm = sys.mapa().getGrafo().planificarMultidestino(origen, destinos, crit);

        List<VerticeG> recorrido = new ArrayList<>();
        for (NodoD q = rm.getRecorridoVertices().getP(); q != null; q = q.getSig()) {
            recorrido.add((VerticeG) q.getDato());
        }
        Map<Integer, Integer> paradas = convertirOrdenAMap(rm.getOrdenParadas());
        canvas.setRutaMultidestino(recorrido, crit, paradas,
                String.format("Multidestino (%d paradas | %.0f km)", rm.getOrdenDestinos().nroElem(), rm.getDistanciaTotalKm()));

        consola.setAjusteLinea(true);
        consola.iniciarBloque("Planificacion Multidestino (Vecino Mas Cercano + Dijkstra)", "MULTIDESTINO", TemaYPFB.CONSOLA_VERDE);
        consola.agregarDato("Planta origen", origen, TemaYPFB.CONSOLA_ORO);
        consola.agregarDato("Criterio", Grafo.nombreCriterio(crit).toUpperCase(), TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Estado", rm.isCompleto() ? "COMPLETO" : "PARCIAL (bloqueos)",
                rm.isCompleto() ? TemaYPFB.CONSOLA_VERDE : TemaYPFB.CONSOLA_NARANJA);
        consola.agregarDato("Total ruta", String.format("%.0f km  |  %.1f h  |  Bs %.0f",
                rm.getDistanciaTotalKm(), rm.getTiempoTotalHoras(), rm.getCostoTotalBs()), TemaYPFB.CONSOLA_VERDE);
        consola.agregarDato("Rendimiento", String.format("%d expandidos  |  %.1f us",
                rm.getExpandidosTotales(), rm.getNanosTotales() / 1000.0), TemaYPFB.CONSOLA_MORADO);
        consola.agregarSeparador();

        String[] ordenNombres = new String[rm.getOrdenDestinos().nroElem() + 1];
        ordenNombres[0] = origen;
        int idx = 1;
        for (NodoD q = rm.getOrdenDestinos().getP(); q != null; q = q.getSig()) {
            ordenNombres[idx++] = String.valueOf(q.getDato());
        }
        consola.agregarRuta("Orden de entregas", ordenNombres);
        consola.agregarSubtitulo("Tramos calculados con Dijkstra (ColaPrioridad):");
        for (NodoD q = rm.getTramosDetalle().getP(); q != null; q = q.getSig()) {
            consola.agregarInfo(String.valueOf(q.getDato()));
        }
        consola.irAlInicio();
    }

    private void ejecutarEscenarioSemilla() {
        long semilla = 2026L;
        try {
            semilla = Long.parseLong(txtSemilla.getText().trim());
        } catch (NumberFormatException ignored) {
            txtSemilla.setText("2026");
        }
        String resumen = sys.mapa().getGrafo().generarEscenarioConSemilla(semilla, chkCorteSemilla.isSelected());
        sys.planta().detectarBajoStockYEncolar("Senkata", 26.0);

        consola.setAjusteLinea(true);
        consola.iniciarBloque("Escenario Aleatorio Reproducible (Semilla " + semilla + ")", "SEMILLA", TemaYPFB.CONSOLA_ORO);
        consola.agregarSalidaColoreada(resumen);
        actualizarVecinosCorte(null);
        canvas.limpiarTrazos();
        onCambio.run();
    }

    private void restaurarEscenarioBase() {
        sys.mapa().getGrafo().restaurarEscenarioBase();
        sys.planta().detectarBajoStockYEncolar("Senkata", 26.0);
        consola.setAjusteLinea(true);
        consola.iniciarBloque("Escenario Base Restaurado", "BASE OK", TemaYPFB.CONSOLA_VERDE);
        consola.agregarExito("Pesos de carreteras (tiempo y costo), stocks base y bloqueos restaurados.");
        actualizarVecinosCorte(null);
        canvas.limpiarTrazos();
        onCambio.run();
    }

    private void ejecutarRecorridoConTrazo(boolean esBfs) {
        String origen = (String) cbOrigen.getSelectedItem();
        if (origen == null) return;
        Grafo g = sys.mapa().getGrafo();
        ResultadoAnalisisGrafo res = esBfs ? g.analizarBFS(origen) : g.analizarDFS(origen);
        String alg = esBfs ? "BFS (Anchura)" : "DFS (Profundidad)";

        Set<String> aristas = convertirListaASet(res.getAristasClave());
        Map<Integer, Integer> orden = convertirOrdenAMap(res.getOrdenVisita());
        canvas.setAristasEspeciales(aristas, TemaYPFB.MORADO_TRAZO, "Arbol " + res.getAlgoritmo() + " desde " + origen, orden);

        consola.setAjusteLinea(true);
        consola.iniciarBloque("Recorrido " + alg + " desde " + origen, res.getAlgoritmo(), TemaYPFB.CONSOLA_MORADO);
        consola.agregarDato("Origen", origen, TemaYPFB.CONSOLA_ORO);
        consola.agregarDato("Alcanzados", res.getVerticesAlcanzados() + " / " + g.nroVertices() + " nodos", TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Aristas arbol", String.valueOf(res.getAristasClave().nroElem()), TemaYPFB.CONSOLA_VERDE);
        consola.agregarSeparador();

        String[] nombres = extraerNombresVertices(res.getRecorrido());
        consola.agregarRuta("Orden de visita", nombres);
        consola.agregarSubtitulo("Secuencia numerada:");
        int paso = 1;
        for (NodoD q = res.getRecorrido().getP(); q != null; q = q.getSig()) {
            VerticeG v = (VerticeG) q.getDato();
            consola.agregarTexto(String.format("  [%02d] ", paso++), TemaYPFB.CONSOLA_MORADO, true);
            consola.agregarTexto(String.format("%-15s", v.getNombre()), TemaYPFB.CONSOLA_TEXTO, true);
            consola.agregarTexto(" (" + v.getTipo() + ")\n", TemaYPFB.CONSOLA_MUTED, false);
        }
        consola.irAlInicio();
    }

    private void ejecutarPrimConTrazo() {
        String origen = (String) cbOrigen.getSelectedItem();
        if (origen == null) return;
        int crit = obtenerCriterio();
        Grafo g = sys.mapa().getGrafo();
        ResultadoAnalisisGrafo res = g.analizarPrim(origen, crit);

        Set<String> aristasMst = convertirListaASet(res.getAristasClave());
        canvas.setCriterioEtiqueta(crit);
        canvas.setAristasEspeciales(aristasMst, TemaYPFB.AZUL_MST,
                "Arbol Prim (MST) por " + Grafo.nombreCriterio(crit), null);

        consola.setAjusteLinea(false);
        consola.iniciarBloque("Arbol de Expansion Minima (Prim)", "PRIM MST", TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Inicio", origen, TemaYPFB.CONSOLA_ORO);
        consola.agregarDato("Criterio", Grafo.nombreCriterio(crit).toUpperCase(), TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Nodos cubiertos", res.getVerticesAlcanzados() + " / " + g.nroVertices(), TemaYPFB.CONSOLA_VERDE);
        consola.agregarDato("Costo total MST", String.format("%.1f %s", res.getTotalPeso(), Grafo.unidad(crit)), TemaYPFB.CONSOLA_VERDE);
        consola.agregarSeparador();

        if (res.getVerticesAlcanzados() < g.nroVertices()) {
            consola.agregarAviso("Red desconectada: existen " + (g.nroVertices() - res.getVerticesAlcanzados()) + " nodos inalcanzables por bloqueos.");
        }
        consola.agregarSubtitulo("Tramos seleccionados:");
        for (NodoD q = res.getAristasTexto().getP(); q != null; q = q.getSig()) {
            consola.agregarInfo(String.valueOf(q.getDato()));
        }
        consola.irAlInicio();
    }

    private void ejecutarKruskalConTrazo() {
        int crit = obtenerCriterio();
        Grafo g = sys.mapa().getGrafo();
        ResultadoAnalisisGrafo res = g.analizarKruskal(crit);

        Set<String> aristasMst = convertirListaASet(res.getAristasClave());
        canvas.setCriterioEtiqueta(crit);
        canvas.setAristasEspeciales(aristasMst, TemaYPFB.AZUL_MST,
                "Arbol Kruskal (MST) por " + Grafo.nombreCriterio(crit), null);

        consola.setAjusteLinea(false);
        consola.iniciarBloque("Arbol de Expansion Minima (Kruskal + Union-Find)", "KRUSKAL MST", TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Criterio", Grafo.nombreCriterio(crit).toUpperCase(), TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Aristas MST", String.valueOf(res.getAristasClave().nroElem()), TemaYPFB.CONSOLA_VERDE);
        consola.agregarDato("Costo total MST", String.format("%.1f %s", res.getTotalPeso(), Grafo.unidad(crit)), TemaYPFB.CONSOLA_VERDE);
        consola.agregarSeparador();
        consola.agregarSubtitulo("Tramos seleccionados en orden ascendente de peso:");
        for (NodoD q = res.getAristasTexto().getP(); q != null; q = q.getSig()) {
            consola.agregarInfo(String.valueOf(q.getDato()));
        }
        consola.irAlInicio();
    }

    private void ejecutarNodosCriticosConTrazo() {
        Grafo g = sys.mapa().getGrafo();
        ListaDoble criticos = g.obtenerNodosCriticos();
        Set<Integer> ids = new HashSet<>();
        for (NodoD q = criticos.getP(); q != null; q = q.getSig()) {
            ids.add(((VerticeG) q.getDato()).getId());
        }
        canvas.setNodosCriticos(ids);

        consola.setAjusteLinea(true);
        consola.iniciarBloque("Analisis de Nodos Criticos (Puntos de Articulacion)", "CRITICOS", TemaYPFB.CONSOLA_ROJO);
        consola.agregarDato("Componentes", String.valueOf(g.nroComponentes()), TemaYPFB.CONSOLA_CIAN);
        consola.agregarDato("Nodos criticos", String.valueOf(criticos.nroElem()),
                criticos.esVacia() ? TemaYPFB.CONSOLA_VERDE : TemaYPFB.CONSOLA_ROJO);
        consola.agregarSeparador();

        if (criticos.esVacia()) {
            consola.agregarExito("La red actual no presenta puntos unicos de falla.");
        } else {
            consola.agregarAviso("Si alguno de estos nodos falla, la red vial se fragmenta:");
            for (NodoD q = criticos.getP(); q != null; q = q.getSig()) {
                VerticeG v = (VerticeG) q.getDato();
                consola.agregarError(v.getNombre() + " (" + v.getTipo() + ") — grado activo: " + g.grado(v));
            }
        }
        consola.irAlInicio();
    }

    private void ejecutarFloyd() {
        int crit = obtenerCriterio();
        consola.setAjusteLinea(false);
        consola.iniciarBloque("Matriz Floyd-Warshall (" + Grafo.nombreCriterio(crit) + ")", "FLOYD", TemaYPFB.CONSOLA_ORO);
        String salida = TemaYPFB.capturarSalida(() -> sys.mapa().getGrafo().mostrarFloyd(crit));
        consola.agregarSalidaColoreada(salida);
    }

    private void ejecutarGradosYRed() {
        consola.setAjusteLinea(false);
        consola.iniciarBloque("Grado, Centralidad (Grado/Cercania/Intermediacion) y Red", "CENTRALIDAD", TemaYPFB.CONSOLA_CIAN);
        String salida = TemaYPFB.capturarSalida(() -> {
            sys.mapa().getGrafo().mostrarGrados();
            System.out.println();
            sys.mapa().getGrafo().mostrarComponentes();
            System.out.println();
            sys.mapa().mostrarRed();
        });
        consola.agregarSalidaColoreada(salida);
    }

    private void mostrarHistorialRutasEnConsola() {
        ListaDoble hist = sys.servicios().getHistorialRutas();
        consola.setAjusteLinea(false);
        consola.iniciarBloque("Historial Persistente de Rutas Calculadas (" + hist.nroElem() + ")", "RUTAS", TemaYPFB.CONSOLA_VERDE);
        if (hist.esVacia()) {
            consola.agregarAviso("Aun no se han registrado calculos de rutas.");
            return;
        }
        int k = 1;
        for (NodoD q = hist.getFin(); q != null; q = q.getAnt()) {
            ResultadoRuta r = (ResultadoRuta) q.getDato();
            consola.agregarInfo(String.format("#%02d [%s] %s", k++, r.getFechaHora(), r));
        }
        consola.irAlInicio();
    }

    private int obtenerCriterio() {
        int idx = cbCriterio.getSelectedIndex();
        if (idx == 1) return Grafo.TIEMPO;
        if (idx == 2) return Grafo.COSTO;
        return Grafo.DISTANCIA;
    }

    private List<VerticeG> extraerRuta(Pila pila) {
        List<VerticeG> lista = new ArrayList<>();
        if (pila == null) return lista;
        Pila aux = new Pila();
        while (!pila.esVacia()) {
            VerticeG v = (VerticeG) pila.eliminar();
            lista.add(v);
            aux.adicionar(v);
        }
        pila.vaciar(aux);
        return lista;
    }

    private void calcularRuta() {
        String origen = (String) cbOrigen.getSelectedItem();
        String destino = (String) cbDestino.getSelectedItem();
        if (origen == null || destino == null) return;
        int crit = obtenerCriterio();
        int modo = cbAlgoritmo.getSelectedIndex();
        Grafo g = sys.mapa().getGrafo();

        // Modo 4: Comparar por Distancia, Tiempo y Costo
        if (modo == 4) {
            consola.setAjusteLinea(true);
            consola.iniciarBloque("Comparativa Multi-Criterio: " + origen + " -> " + destino, "3 CRITERIOS", TemaYPFB.CONSOLA_ORO);
            int[] crits = {Grafo.DISTANCIA, Grafo.TIEMPO, Grafo.COSTO};
            List<VerticeG> rutaMostrar = new ArrayList<>();
            for (int i = 0; i < crits.length; i++) {
                ResultadoRuta rc = g.buscarRutaColaPrioridad(origen, destino, crits[i]);
                if (i > 0) consola.agregarSeparador();
                if (rc != null && rc.getRuta() != null) {
                    List<VerticeG> nodos = extraerRuta(rc.getRuta());
                    if (crits[i] == crit || rutaMostrar.isEmpty()) rutaMostrar = nodos;
                    escribirBloqueRuta(rc, nodos, crits[i]);
                } else {
                    consola.agregarError("Sin ruta disponible para criterio " + Grafo.nombreCriterio(crits[i]));
                }
            }
            ResultadoRuta guardar = g.buscarRutaColaPrioridad(origen, destino, crit);
            if (guardar != null && guardar.getRuta() != null) {
                sys.servicios().guardarResultadoRuta(guardar);
                onCambio.run();
            }
            canvas.setRutaResaltada(rutaMostrar, crit);
            consola.irAlInicio();
            return;
        }

        List<VerticeG> rutaVisual = new ArrayList<>();
        consola.setAjusteLinea(true);
        String[] tags = {"DIJKSTRA CP", "A*", "DIJKSTRA", "COMPARATIVA"};
        consola.iniciarBloque("Ruta Optima: " + origen + " -> " + destino, tags[Math.min(modo, 3)], TemaYPFB.CONSOLA_VERDE);

        ResultadoRuta rCP = null;
        ResultadoRuta rA = null;
        ResultadoRuta rD = null;

        if (modo == 0 || modo == 3) {
            rCP = g.buscarRutaColaPrioridad(origen, destino, crit);
            if (rCP != null && rCP.getRuta() != null) {
                rutaVisual = extraerRuta(rCP.getRuta());
                escribirBloqueRuta(rCP, rutaVisual, crit);
                sys.servicios().guardarResultadoRuta(rCP);
            } else {
                consola.agregarError("[Dijkstra ColaPrioridad] Sin ruta entre " + origen + " y " + destino + ".");
            }
        }
        if (modo == 1 || modo == 3) {
            rA = g.buscarRuta(origen, destino, crit, true);
            if (rA != null && rA.getRuta() != null) {
                List<VerticeG> listaA = extraerRuta(rA.getRuta());
                if (rutaVisual.isEmpty()) rutaVisual = listaA;
                if (modo == 3) consola.agregarSeparador();
                escribirBloqueRuta(rA, listaA, crit);
                if (modo == 1) sys.servicios().guardarResultadoRuta(rA);
            } else {
                consola.agregarError("[A*] Sin ruta entre " + origen + " y " + destino + ".");
            }
        }
        if (modo == 2 || modo == 3) {
            rD = g.buscarRuta(origen, destino, crit, false);
            if (rD != null && rD.getRuta() != null) {
                List<VerticeG> listaD = extraerRuta(rD.getRuta());
                if (rutaVisual.isEmpty()) rutaVisual = listaD;
                if (modo == 3) consola.agregarSeparador();
                escribirBloqueRuta(rD, listaD, crit);
                if (modo == 2) sys.servicios().guardarResultadoRuta(rD);
            } else {
                consola.agregarError("[Dijkstra] Sin ruta entre " + origen + " y " + destino + ".");
            }
        }

        if (modo == 3 && rA != null && rCP != null && rA.getRuta() != null && rCP.getRuta() != null) {
            consola.agregarSeparador();
            int ahorro = rCP.getExpandidos() - rA.getExpandidos();
            consola.agregarExito("Comparativa: A* expandio " + rA.getExpandidos()
                    + " nodos vs Dijkstra (ColaPrioridad) " + rCP.getExpandidos()
                    + " nodos (ahorro heuristico: " + ahorro + ").");
        }

        String bloqueos = g.obtenerResumenBloqueos();
        if (!bloqueos.isEmpty()) {
            consola.agregarSeparador();
            consola.agregarAviso("Carreteras bloqueadas activas: " + bloqueos);
        }

        canvas.setRutaResaltada(rutaVisual, crit);
        consola.irAlInicio();
        onCambio.run();
    }

    private void escribirBloqueRuta(ResultadoRuta r, List<VerticeG> nodos, int crit) {
        String[] nombres = new String[nodos.size()];
        for (int i = 0; i < nodos.size(); i++) {
            nombres[i] = nodos.get(i).getNombre();
        }
        consola.agregarSubtitulo("Algoritmo [" + r.getAlgoritmo() + "] • Criterio: " + Grafo.nombreCriterio(crit).toUpperCase());
        consola.agregarRuta("Camino optimo", nombres);
        consola.agregarDato("Total optimo", String.format("%.1f %s", r.getTotal(), Grafo.unidad(crit)), TemaYPFB.CONSOLA_VERDE);
        consola.agregarDato("Detalle", String.format("%.0f km  |  %.1f h  |  Bs %.0f",
                r.getDistanciaKm(), r.getTiempoHoras(), r.getCostoBs()), TemaYPFB.CONSOLA_CIAN);
        double microSeg = r.getNanos() / 1000.0;
        consola.agregarDato("Rendimiento", String.format("%d nodos expandidos  |  %.1f us",
                r.getExpandidos(), microSeg), TemaYPFB.CONSOLA_MORADO);
    }

    private void cambiarEstadoCarretera(boolean habilitar) {
        String a = (String) cbCorteA.getSelectedItem();
        String bRaw = (String) cbCorteB.getSelectedItem();
        if (a == null || bRaw == null) return;
        String b = limpiarNombreVecino(bRaw);
        String ori = (String) cbOrigen.getSelectedItem();
        String des = (String) cbDestino.getSelectedItem();
        int crit = obtenerCriterio();

        Grafo g = sys.mapa().getGrafo();
        VerticeG va = g.buscar(a);
        VerticeG vb = g.buscar(b);
        if (va == null || vb == null || g.buscarArista(va, vb) == null) {
            JOptionPane.showMessageDialog(this,
                    "No existe una carretera directa entre " + a + " y " + b + ".",
                    "Carretera no encontrada", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean estadoPrevio = g.estaHabilitada(a, b);
        String reporte = sys.mapa().simularCambioYRecalcular(a, b, habilitar, ori, des, crit);
        sys.planta().registrarCambioCarretera(a, b, estadoPrevio, habilitar);

        consola.setAjusteLinea(true);
        consola.iniciarBloque(
                (habilitar ? "Carretera Habilitada: " : "Corte Vial y Recalculo: ") + a + " <-> " + b,
                habilitar ? "HABILITADA" : "BLOQUEADA",
                habilitar ? TemaYPFB.CONSOLA_VERDE : TemaYPFB.CONSOLA_ROJO);
        consola.agregarSalidaColoreada(reporte);

        // Resaltar automaticamente la nueva ruta recalculada en el mapa
        ResultadoRuta nueva = (ori != null && des != null) ? g.buscarRutaColaPrioridad(ori, des, crit) : null;
        if (nueva != null && nueva.getRuta() != null) {
            canvas.setRutaResaltada(extraerRuta(nueva.getRuta()), crit);
            sys.servicios().guardarResultadoRuta(nueva);
        } else {
            canvas.limpiarTrazos();
        }

        actualizarVecinosCorte(b);
        onCambio.run();
    }

    private String limpiarNombreVecino(String item) {
        int idx = item.indexOf(" [");
        return idx > 0 ? item.substring(0, idx).trim() : item.trim();
    }

    private void actualizarVecinosCorte(String seleccionPreferida) {
        String nodoA = (String) cbCorteA.getSelectedItem();
        cbCorteB.removeAllItems();
        if (nodoA == null) return;

        ListaDoble vecinos = sys.mapa().getGrafo().obtenerVecinos(nodoA);
        String itemElegir = null;
        for (NodoD q = vecinos.getP(); q != null; q = q.getSig()) {
            Arista ar = (Arista) q.getDato();
            String dest = ar.getDestino().getNombre();
            String item = dest + (ar.isHabilitada() ? " [ACTIVA]" : " [BLOQUEADA]");
            cbCorteB.addItem(item);
            if (seleccionPreferida != null && dest.equalsIgnoreCase(seleccionPreferida)) {
                itemElegir = item;
            }
        }
        if (itemElegir != null) {
            cbCorteB.setSelectedItem(itemElegir);
        }
    }

    private Set<String> convertirListaASet(ListaDoble lista) {
        Set<String> set = new HashSet<>();
        for (NodoD q = lista.getP(); q != null; q = q.getSig()) {
            set.add(String.valueOf(q.getDato()));
        }
        return set;
    }

    private Map<Integer, Integer> convertirOrdenAMap(int[] orden) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < orden.length; i++) {
            if (orden[i] > 0) map.put(i, orden[i]);
        }
        return map;
    }

    private String[] extraerNombresVertices(ListaDoble vertices) {
        String[] nombres = new String[vertices.nroElem()];
        int i = 0;
        for (NodoD q = vertices.getP(); q != null; q = q.getSig()) {
            nombres[i++] = ((VerticeG) q.getDato()).getNombre();
        }
        return nombres;
    }

    public void refrescar(SistemaYPFB sysActual) {
        this.sys = sysActual;
        canvas.setGrafo(sys.mapa().getGrafo());

        String selOri = (String) cbOrigen.getSelectedItem();
        String selDes = (String) cbDestino.getSelectedItem();
        String selA = (String) cbCorteA.getSelectedItem();
        String selBRaw = (String) cbCorteB.getSelectedItem();
        String selB = selBRaw != null ? limpiarNombreVecino(selBRaw) : "Cochabamba";

        actualizandoCombosCorte = true;
        try {
            cbOrigen.removeAllItems();
            cbDestino.removeAllItems();
            cbCorteA.removeAllItems();

            Grafo g = sys.mapa().getGrafo();
            for (int i = 0; i < g.nroVertices(); i++) {
                String nombre = g.getVertice(i).getNombre();
                cbOrigen.addItem(nombre);
                cbDestino.addItem(nombre);
                cbCorteA.addItem(nombre);
            }

            seleccionarODefault(cbOrigen, selOri, "Senkata");
            seleccionarODefault(cbDestino, selDes, "Santa Cruz");
            seleccionarODefault(cbCorteA, selA, "Oruro");
            actualizarVecinosCorte(selB);
        } finally {
            actualizandoCombosCorte = false;
        }
        canvas.repaint();
    }

    private void seleccionarODefault(JComboBox<String> cb, String previo, String defecto) {
        if (previo != null) {
            cb.setSelectedItem(previo);
            if (previo.equals(cb.getSelectedItem())) return;
        }
        cb.setSelectedItem(defecto);
    }
}
