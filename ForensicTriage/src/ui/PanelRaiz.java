package ui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/** Todo el contenido de la aplicación: menú lateral + cabecera con botones + la pantalla activa. */
public class PanelRaiz extends JPanel {
    // id, texto del menú, icono, título de la pantalla, subtítulo
    private static final String[][] SECCIONES = {
            {"evidencias", "Evidencias", "lista", "Evidencias digitales", "Carga, revisa y edita lo que hay que analizar."},
            {"comparativa", "Comparativa", "barras", "Backtracking frente a Greedy", "¿Merece la pena el algoritmo exacto o basta la heurística?"},
            {"traza", "Traza paso a paso", "traza", "Traza de ejecución", "Cada decisión que toma el algoritmo, explicada línea a línea."},
            {"busqueda", "Búsqueda binaria", "buscar", "Búsqueda binaria", "Encontrar una evidencia por ID descartando la mitad en cada paso."},
            {"custodia", "Cadena de custodia", "pila", "Cadena de custodia", "Historial de acciones guardado en una pila (LIFO)."},
    };

    private final Modelo modelo = new Modelo();
    private final CardLayout cartas = new CardLayout();
    private final JPanel zona = new JPanel(cartas);
    private final Map<String, BotonNav> navs = new LinkedHashMap<>();
    private final JLabel lblTitulo = Tema.etiqueta(" ", Tema.fb(28), Tema.TEXTO);
    private final JLabel lblSub = Tema.etiqueta(" ", Tema.f(14), Tema.APAGADO);
    private final CampoNumero campoLimite = new CampoNumero(50, 0, 100000, 5);
    private final JLabel lblEstado1 = Tema.etiqueta(" ", Tema.fb(15), Tema.TEXTO);
    private final JLabel lblEstado2 = Tema.etiqueta(" ", Tema.f(12), Tema.APAGADO);

    public PanelRaiz() {
        Tema.instalar();
        setLayout(new BorderLayout());
        setBackground(Tema.FONDO);
        add(crearLateral(), BorderLayout.WEST);
        add(crearCentro(), BorderLayout.CENTER);

        campoLimite.alCambiar(() -> modelo.setLimite(campoLimite.getValor()));
        modelo.alCambiar(() -> {
            campoLimite.setValor(modelo.limite());
            actualizarEstado();
        });
        modelo.setNavegador(this::navegar);
        navegar("evidencias");
        actualizarEstado();
    }

    // ===================== Construcción =====================

    private JPanel crearLateral() {
        JPanel lateral = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Tema.LATERAL);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.BORDE);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        lateral.setOpaque(false);
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBorder(BorderFactory.createEmptyBorder(22, 12, 18, 12));
        lateral.setPreferredSize(new Dimension(246, 0));

        lateral.add(new Logo());
        lateral.add(Box.createVerticalStrut(26));
        lateral.add(Tema.etiqueta("   MENÚ", Tema.fb(11), new Color(0x5C6E91)));
        lateral.add(Box.createVerticalStrut(8));

        ButtonGroup grupo = new ButtonGroup();
        for (String[] s : SECCIONES) {
            BotonNav b = new BotonNav(s[1], s[2]);
            b.addActionListener(e -> navegar(s[0]));
            grupo.add(b);
            navs.put(s[0], b);
            lateral.add(b);
            lateral.add(Box.createVerticalStrut(4));
        }
        lateral.add(Box.createVerticalGlue());

        Tarjeta estado = new Tarjeta();
        estado.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        estado.setLayout(new BoxLayout(estado, BoxLayout.Y_AXIS));
        estado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        estado.setAlignmentX(0f);
        estado.add(Tema.etiqueta("ESTADO", Tema.fb(10), Tema.APAGADO));
        estado.add(Box.createVerticalStrut(4));
        estado.add(lblEstado1);
        estado.add(lblEstado2);
        lateral.add(estado);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(Tema.etiqueta("  2.º DAM · Programación Avanzada", Tema.f(11), new Color(0x5C6E91)));
        return lateral;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(crearCabecera(), BorderLayout.NORTH);

        zona.setOpaque(false);
        zona.setBorder(BorderFactory.createEmptyBorder(4, 28, 24, 28));
        zona.add(new VistaEvidencias(modelo), "evidencias");
        zona.add(new VistaComparativa(modelo), "comparativa");
        zona.add(new VistaTraza(modelo), "traza");
        zona.add(new VistaBusqueda(modelo), "busqueda");
        zona.add(new VistaCustodia(modelo), "custodia");
        centro.add(zona, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(0, 18));
        cab.setOpaque(false);
        cab.setBorder(BorderFactory.createEmptyBorder(26, 28, 14, 28));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSub);

        JPanel limite = new JPanel();
        limite.setOpaque(false);
        limite.setLayout(new BoxLayout(limite, BoxLayout.Y_AXIS));
        limite.add(Tema.etiqueta("LÍMITE DE TIEMPO (MIN)", Tema.fb(10), Tema.APAGADO));
        limite.add(Box.createVerticalStrut(5));
        campoLimite.setPreferredSize(new Dimension(190, 38));
        campoLimite.setMaximumSize(new Dimension(190, 38));
        campoLimite.setAlignmentX(0f);
        limite.add(campoLimite);

        JPanel fila1 = new JPanel(new BorderLayout());
        fila1.setOpaque(false);
        fila1.add(textos, BorderLayout.WEST);
        fila1.add(limite, BorderLayout.EAST);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        BotonRedondo abrir = new BotonRedondo("Abrir CSV…", Tema.APAGADO, BotonRedondo.Tipo.CONTORNO);
        BotonRedondo pequeno = new BotonRedondo("Ejemplo pequeño", Tema.ACENTO, BotonRedondo.Tipo.SUAVE);
        BotonRedondo grande = new BotonRedondo("Ejemplo grande", Tema.ACENTO, BotonRedondo.Tipo.SUAVE);
        abrir.addActionListener(e -> abrirCSV());
        pequeno.addActionListener(e -> cargarEjemplo("datos/caso_pequeno.csv", 50));
        grande.addActionListener(e -> cargarEjemplo("datos/caso_grande.csv", 145));
        izq.add(abrir);
        izq.add(pequeno);
        izq.add(grande);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        der.setOpaque(false);
        BotonRedondo bt = new BotonRedondo("Backtracking", Tema.AZUL, BotonRedondo.Tipo.RELLENO);
        BotonRedondo gr = new BotonRedondo("Greedy", Tema.NARANJA, BotonRedondo.Tipo.RELLENO);
        BotonRedondo cmp = new BotonRedondo("Comparar ambos", Tema.VERDE, BotonRedondo.Tipo.RELLENO);
        bt.addActionListener(e -> ejecutar(true, false));
        gr.addActionListener(e -> ejecutar(false, false));
        cmp.addActionListener(e -> ejecutar(true, true));
        der.add(bt);
        der.add(gr);
        der.add(cmp);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(izq, BorderLayout.WEST);
        barra.add(der, BorderLayout.EAST);

        cab.add(fila1, BorderLayout.NORTH);
        cab.add(barra, BorderLayout.SOUTH);
        return cab;
    }

    // ===================== Acciones =====================

    private void navegar(String id) {
        cartas.show(zona, id);
        navs.get(id).setSelected(true);
        for (String[] s : SECCIONES) {
            if (s[0].equals(id)) {
                lblTitulo.setText(s[3]);
                lblSub.setText(s[4]);
            }
        }
    }

    private void abrirCSV() {
        File datos = new File("datos");
        JFileChooser fc = new JFileChooser(datos.isDirectory() ? datos : new File("."));
        fc.setFileFilter(new FileNameExtensionFilter("Ficheros CSV", "csv"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) cargar(fc.getSelectedFile().getPath(), -1);
    }

    private void cargarEjemplo(String ruta, int limiteSugerido) {
        if (!new File(ruta).exists()) {
            Dialogos.aviso(this, "No encuentro el fichero",
                    "No existe «" + ruta + "».\nEjecuta la aplicación desde la carpeta raíz del proyecto (la que contiene «datos») o usa «Abrir CSV…».");
            return;
        }
        cargar(ruta, limiteSugerido);
    }

    private void cargar(String ruta, int limiteSugerido) {
        String error = modelo.cargar(ruta);
        if (error != null) {
            Dialogos.aviso(this, "No se pudo cargar", error);
            return;
        }
        if (limiteSugerido >= 0) campoLimite.setValor(limiteSugerido);
        navegar("evidencias");
    }

    /** exacto=true: Backtracking; exacto=false: Greedy; comparar=true: los dos a la vez. */
    private void ejecutar(boolean exacto, boolean comparar) {
        if (modelo.tamanio() == 0) {
            Dialogos.aviso(this, "Sin evidencias", "Carga primero un CSV o uno de los ejemplos.");
            return;
        }
        if (exacto && modelo.tamanio() > 26 && !Dialogos.confirmar(this, "Puede tardar mucho",
                "Backtracking con " + modelo.tamanio() + " evidencias puede tardar mucho, porque el trabajo se duplica con cada evidencia nueva (2ⁿ).\n¿Quieres continuar?")) {
            return;
        }
        if (comparar) modelo.comparar();
        else modelo.ejecutar(exacto);
    }

    private void actualizarEstado() {
        int n = modelo.tamanio();
        lblEstado1.setText(n + (n == 1 ? " evidencia" : " evidencias"));
        lblEstado2.setText("Límite: " + modelo.limite() + " min");
    }

    // ===================== Componentes del menú =====================

    private static class Logo extends JComponent {
        Logo() { setPreferredSize(new Dimension(220, 52)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 52)); setAlignmentX(0f); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setPaint(new GradientPaint(4, 4, Tema.ACENTO, 44, 44, Tema.AZUL));
            g.fillRoundRect(4, 4, 42, 42, 14, 14);
            Iconos.dibujar(g, "buscar", 14, 14, 22, Color.WHITE);
            g.setFont(Tema.fb(18));
            g.setColor(Tema.TEXTO);
            Tema.texto(g, "ForensicTriage", 58, 2, 24);
            g.setFont(Tema.f(11));
            g.setColor(Tema.APAGADO);
            Tema.texto(g, "Priorizador de evidencias", 58, 24, 16);
            g.dispose();
        }
    }

    private static class BotonNav extends JToggleButton {
        private final String icono;

        BotonNav(String texto, String icono) {
            super(texto);
            this.icono = icono;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setAlignmentX(0f);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override public Dimension getPreferredSize() { return new Dimension(220, 46); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 46); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth(), h = getHeight();
            boolean sel = isSelected(), hover = getModel().isRollover();
            if (sel) {
                g.setColor(Tema.alfa(Tema.ACENTO, 30));
                g.fillRoundRect(0, 0, w, h, 14, 14);
                g.setColor(Tema.ACENTO);
                g.fillRoundRect(0, 11, 4, h - 22, 4, 4);
            } else if (hover) {
                g.setColor(Tema.alfa(Color.WHITE, 12));
                g.fillRoundRect(0, 0, w, h, 14, 14);
            }
            Color c = sel ? Tema.ACENTO : hover ? Tema.TEXTO : Tema.APAGADO;
            Iconos.dibujar(g, icono, 18, (h - 20) / 2, 20, c);
            g.setFont(sel ? Tema.fb(14) : Tema.f(14));
            g.setColor(sel ? Tema.TEXTO : c);
            Tema.texto(g, getText(), 52, 0, h);
            g.dispose();
        }
    }
}
