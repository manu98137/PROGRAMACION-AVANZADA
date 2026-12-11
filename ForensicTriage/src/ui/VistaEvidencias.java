package ui;

import modelo.Evidencia;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

/** Pantalla "Evidencias": resumen en números, tabla con colores y botones para añadir/modificar/eliminar. */
public class VistaEvidencias extends JPanel {
    private static final Color[] CATEGORIAS = {Tema.AZUL, Tema.VERDE, Tema.MORADO, Tema.AMBAR, Tema.ROJO, Tema.ACENTO, Tema.NARANJA};
    private static final String[] COLUMNAS = {"ID", "Nombre", "Categoría", "Tiempo", "Valor", "Ratio valor/min", "Backtracking", "Greedy"};

    private final Modelo m;
    private List<Evidencia> filas = List.of();
    private double maxRatio = 1;

    private final JTable tabla = new JTable(new ModeloTabla());
    private final CardLayout cartas = new CardLayout();
    private final JPanel zonaTabla = new JPanel(cartas);
    private final Kpi kEvid = new Kpi("Evidencias", Tema.ACENTO);
    private final Kpi kTiempo = new Kpi("Tiempo total", Tema.AZUL);
    private final Kpi kValor = new Kpi("Valor total", Tema.VERDE);
    private final Kpi kRatio = new Kpi("Mejor ratio", Tema.AMBAR);

    public VistaEvidencias(Modelo m) {
        this.m = m;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.add(kEvid);
        kpis.add(kTiempo);
        kpis.add(kValor);
        kpis.add(kRatio);
        add(kpis, BorderLayout.NORTH);

        prepararTabla();
        JScrollPane sp = Tema.scroll(tabla);
        sp.setColumnHeaderView(tabla.getTableHeader());
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(Tema.TARJETA);

        zonaTabla.setOpaque(false);
        zonaTabla.add(sp, "tabla");
        zonaTabla.add(vacio(), "vacio");

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tarjeta.setLayout(new BorderLayout(0, 12));
        tarjeta.add(zonaTabla, BorderLayout.CENTER);
        tarjeta.add(crearBotones(), BorderLayout.SOUTH);
        add(tarjeta, BorderLayout.CENTER);

        m.alCambiar(this::refrescar);
        refrescar();
    }

    // ---------- Construcción ----------
    private JPanel vacio() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.TARJETA);
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel t = Tema.etiqueta("Todavía no hay evidencias", Tema.fb(20), Tema.TEXTO);
        JLabel s = Tema.etiqueta("Pulsa «Ejemplo pequeño» o «Ejemplo grande» arriba, abre un CSV o añade una a mano.", Tema.f(14), Tema.APAGADO);
        t.setAlignmentX(0.5f);
        s.setAlignmentX(0.5f);
        c.add(t);
        c.add(Box.createVerticalStrut(8));
        c.add(s);
        p.add(c);
        return p;
    }

    private JPanel crearBotones() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        BotonRedondo anadir = new BotonRedondo("Añadir evidencia", Tema.VERDE, BotonRedondo.Tipo.RELLENO);
        BotonRedondo modificar = new BotonRedondo("Modificar", Tema.AZUL, BotonRedondo.Tipo.SUAVE);
        BotonRedondo eliminar = new BotonRedondo("Eliminar", Tema.ROJO, BotonRedondo.Tipo.SUAVE);
        anadir.addActionListener(e -> anadir());
        modificar.addActionListener(e -> modificar());
        eliminar.addActionListener(e -> eliminar());
        izq.add(anadir);
        izq.add(modificar);
        izq.add(eliminar);
        p.add(izq, BorderLayout.WEST);
        p.add(new Leyenda(), BorderLayout.EAST);
        return p;
    }

    private void prepararTabla() {
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Tema.TARJETA);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFocusable(false);
        Celda celda = new Celda();
        tabla.setDefaultRenderer(Object.class, celda);
        tabla.setDefaultRenderer(Integer.class, celda);
        tabla.setDefaultRenderer(Double.class, celda);
        JTableHeader h = tabla.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new Cabecera());
        h.setPreferredSize(new Dimension(100, 38));
        int[] anchos = {80, 280, 140, 90, 80, 180, 140, 100};
        for (int i = 0; i < anchos.length; i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }

    // ---------- Refresco ----------
    private void refrescar() {
        filas = m.evidencias();
        maxRatio = filas.stream().mapToDouble(Evidencia::getRatioHeuristico).max().orElse(1);
        ((AbstractTableModel) tabla.getModel()).fireTableDataChanged();
        cartas.show(zonaTabla, filas.isEmpty() ? "vacio" : "tabla");

        kEvid.set(String.valueOf(filas.size()), "cargadas");
        kTiempo.set(Tema.num(m.sumaTiempos()) + " min", "si se analizara todo");
        kValor.set(Tema.num(m.sumaValores()), "valor probatorio de todo");
        Evidencia mejor = m.mejorRatio();
        kRatio.set(mejor == null ? "—" : Tema.dec(mejor.getRatioHeuristico(), 2), mejor == null ? " " : mejor.getId() + " · " + mejor.getNombre());
        tabla.repaint();
    }

    // ---------- Acciones ----------
    private void anadir() {
        CampoTexto id = new CampoTexto("", 12), nombre = new CampoTexto("", 12), cat = new CampoTexto("", 12);
        CampoNumero t = new CampoNumero(10, 1, 10000, 1);
        CampoNumero v = new CampoNumero(50, 0, 100000, 5);
        boolean ok = Dialogos.formulario(this, "Añadir evidencia",
                new String[]{"ID (ej. EV-25)", "Nombre", "Categoría", "Tiempo de análisis (min)", "Valor probatorio"},
                new JComponent[]{id, nombre, cat, t, v},
                () -> {
                    String sid = id.getText().trim();
                    if (sid.isEmpty()) return "El ID es obligatorio.";
                    if (nombre.getText().trim().isEmpty()) return "El nombre es obligatorio.";
                    for (Evidencia e : m.evidencias()) if (e.getId().equalsIgnoreCase(sid)) return "Ya existe una evidencia con el ID " + sid + ".";
                    return null;
                }, "Añadir");
        if (!ok) return;
        String c = cat.getText().trim().isEmpty() ? "OTRA" : cat.getText().trim().toUpperCase();
        m.anadir(new Evidencia(id.getText().trim(), nombre.getText().trim(), c, t.getValor(), v.getValor()));
    }

    private void modificar() {
        Evidencia e = seleccionada();
        if (e == null) return;
        CampoNumero t = new CampoNumero(e.getTiempoMin(), 1, 10000, 1);
        CampoNumero v = new CampoNumero(e.getValorProbatorio(), 0, 100000, 5);
        if (Dialogos.formulario(this, "Modificar " + e.getId(), new String[]{"Tiempo de análisis (min)", "Valor probatorio"},
                new JComponent[]{t, v}, null, "Guardar")) {
            m.modificar(e, t.getValor(), v.getValor());
        }
    }

    private void eliminar() {
        Evidencia e = seleccionada();
        if (e == null) return;
        if (Dialogos.confirmar(this, "Eliminar evidencia", "¿Seguro que quieres eliminar " + e.getId() + " (" + e.getNombre() + ")?")) {
            m.eliminar(e.getId());
        }
    }

    private Evidencia seleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.aviso(this, "Selecciona una fila", "Haz clic primero en la evidencia de la tabla que quieres modificar o eliminar.");
            return null;
        }
        return filas.get(tabla.convertRowIndexToModel(fila));
    }

    // ---------- Clases internas ----------
    private class ModeloTabla extends AbstractTableModel {
        @Override public int getRowCount() { return filas.size(); }
        @Override public int getColumnCount() { return COLUMNAS.length; }
        @Override public String getColumnName(int c) { return COLUMNAS[c]; }
        @Override public Class<?> getColumnClass(int c) {
            return c == 3 || c == 4 ? Integer.class : c == 5 ? Double.class : String.class;
        }
        @Override public Object getValueAt(int r, int c) {
            Evidencia e = filas.get(r);
            switch (c) {
                case 0: return e.getId();
                case 1: return e.getNombre();
                case 2: return e.getCategoria();
                case 3: return e.getTiempoMin();
                case 4: return e.getValorProbatorio();
                case 5: return e.getRatioHeuristico();
                case 6: return m.enBT(e.getId()) ? "1" : "0";
                default: return m.enGR(e.getId()) ? "1" : "0";
            }
        }
    }

    /** Dibuja cada celda a mano: ID en color, categoría como "pastilla", barra de ratio, círculos de selección... */
    private class Celda extends JComponent implements TableCellRenderer {
        private int col;
        private String texto = "";
        private Color fondo = Tema.TARJETA;
        private boolean enBT, enGR;
        private double ratioRel;
        private Color colorCat = Tema.AZUL;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int c) {
            col = t.convertColumnIndexToModel(c);
            Evidencia e = filas.get(t.convertRowIndexToModel(row));
            enBT = m.enBT(e.getId());
            enGR = m.enGR(e.getId());
            Color base = row % 2 == 0 ? Tema.TARJETA : Tema.TARJETA_ALT;
            if (sel) base = new Color(0x1F3A5F);
            else if (enBT && enGR) base = Tema.mezclar(base, Tema.VERDE, 0.13f);
            else if (enBT) base = Tema.mezclar(base, Tema.AZUL, 0.17f);
            else if (enGR) base = Tema.mezclar(base, Tema.NARANJA, 0.17f);
            fondo = base;
            switch (col) {
                case 0: texto = e.getId(); break;
                case 1: texto = e.getNombre(); break;
                case 2: texto = e.getCategoria(); colorCat = CATEGORIAS[Math.abs(e.getCategoria().hashCode()) % CATEGORIAS.length]; break;
                case 3: texto = e.getTiempoMin() + " min"; break;
                case 4: texto = String.valueOf(e.getValorProbatorio()); break;
                case 5: texto = Tema.dec(e.getRatioHeuristico(), 2); ratioRel = e.getRatioHeuristico() / maxRatio; break;
                default: texto = ""; break;
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth(), h = getHeight();
            g.setColor(fondo);
            g.fillRect(0, 0, w, h);
            switch (col) {
                case 0:
                    g.setFont(Tema.monoNegrita(13));
                    g.setColor(Tema.ACENTO);
                    Tema.texto(g, texto, 14, 0, h);
                    break;
                case 1:
                    g.setFont(Tema.f(14));
                    g.setColor(Tema.TEXTO);
                    Tema.texto(g, texto, 12, 0, h);
                    break;
                case 2: {
                    g.setFont(Tema.fb(11));
                    int pw = g.getFontMetrics().stringWidth(texto) + 20;
                    g.setColor(Tema.alfa(colorCat, 42));
                    g.fillRoundRect(10, (h - 24) / 2, pw, 24, 24, 24);
                    g.setColor(Tema.aclarar(colorCat, 0.2f));
                    Tema.texto(g, texto, 20, 0, h);
                    break;
                }
                case 3:
                case 4:
                    g.setFont(Tema.f(14));
                    g.setColor(Tema.TEXTO);
                    Tema.textoDerecha(g, texto, w - 16, 0, h);
                    break;
                case 5: {
                    int barraW = w - 80;
                    g.setColor(Tema.alfa(Color.WHITE, 16));
                    g.fillRoundRect(12, h / 2 - 3, barraW, 6, 6, 6);
                    g.setPaint(new GradientPaint(12, 0, Tema.ACENTO, 12 + barraW, 0, Tema.VERDE));
                    g.fillRoundRect(12, h / 2 - 3, Math.max(4, (int) (barraW * ratioRel)), 6, 6, 6);
                    g.setFont(Tema.f(13));
                    g.setColor(Tema.APAGADO);
                    Tema.textoDerecha(g, texto, w - 10, 0, h);
                    break;
                }
                default: {
                    boolean on = col == 6 ? enBT : enGR;
                    Color c = col == 6 ? Tema.AZUL : Tema.NARANJA;
                    int d = 16, x = (w - d) / 2, y = (h - d) / 2;
                    if (on) {
                        g.setColor(Tema.alfa(c, 60));
                        g.fillOval(x - 4, y - 4, d + 8, d + 8);
                        g.setColor(c);
                        g.fillOval(x, y, d, d);
                        g.setColor(Color.WHITE);
                        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.drawPolyline(new int[]{x + 4, x + 7, x + 12}, new int[]{y + 8, y + 11, y + 5}, 3);
                    } else {
                        g.setColor(Tema.BORDE);
                        g.setStroke(new BasicStroke(1.5f));
                        g.drawOval(x, y, d, d);
                    }
                }
            }
            g.dispose();
        }
    }

    private static class Cabecera extends JLabel implements TableCellRenderer {
        Cabecera() {
            setFont(Tema.fb(11));
            setForeground(Tema.APAGADO);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            int mc = t.convertColumnIndexToModel(c);
            setText(String.valueOf(v).toUpperCase());
            setHorizontalAlignment(mc == 3 || mc == 4 ? RIGHT : mc >= 6 ? CENTER : LEFT);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(new Color(0x101A2F));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Tema.BORDE);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
            super.paintComponent(g);
        }
    }

    private static class Leyenda extends JComponent {
        Leyenda() { setPreferredSize(new Dimension(400, 38)); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setFont(Tema.f(12));
            String[] t = {"Elegida por ambos", "Solo Greedy", "Solo Backtracking"};
            Color[] c = {Tema.VERDE, Tema.NARANJA, Tema.AZUL};
            int x = getWidth();
            for (int i = 0; i < t.length; i++) {
                int tw = g.getFontMetrics().stringWidth(t[i]);
                x -= tw;
                g.setColor(Tema.APAGADO);
                Tema.texto(g, t[i], x, 0, getHeight());
                x -= 18;
                g.setColor(c[i]);
                g.fillOval(x, getHeight() / 2 - 5, 10, 10);
                x -= 16;
            }
            g.dispose();
        }
    }
}
