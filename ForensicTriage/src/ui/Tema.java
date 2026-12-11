package ui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Colores, fuentes y pequeñas ayudas de dibujo compartidas por toda la interfaz. */
public final class Tema {
    public static final Color FONDO = new Color(0x0B1220);
    public static final Color LATERAL = new Color(0x0E1627);
    public static final Color TARJETA = new Color(0x141F36);
    public static final Color TARJETA_ALT = new Color(0x182641);
    public static final Color CAMPO = new Color(0x0C1426);
    public static final Color BORDE = new Color(0x24324F);
    public static final Color TEXTO = new Color(0xE6EDF7);
    public static final Color APAGADO = new Color(0x8FA1BF);
    public static final Color ACENTO = new Color(0x22D3EE);
    public static final Color AZUL = new Color(0x3B82F6);
    public static final Color NARANJA = new Color(0xFB923C);
    public static final Color VERDE = new Color(0x34D399);
    public static final Color ROJO = new Color(0xF87171);
    public static final Color AMBAR = new Color(0xFBBF24);
    public static final Color MORADO = new Color(0xA78BFA);

    public static final Locale ES = Locale.forLanguageTag("es-ES");

    private static final String FAMILIA = elegir(
            new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Ubuntu", "Noto Sans", "DejaVu Sans"}, Font.SANS_SERIF);
    private static final String MONO = elegir(
            new String[]{"Cascadia Mono", "Consolas", "Menlo", "DejaVu Sans Mono"}, Font.MONOSPACED);

    private Tema() { }

    private static String elegir(String[] candidatas, String defecto) {
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String c : candidatas) if (disponibles.contains(c)) return c;
        return defecto;
    }

    // ---------- Fuentes ----------
    public static Font f(float tam) { return new Font(FAMILIA, Font.PLAIN, 12).deriveFont(tam); }
    public static Font fb(float tam) { return new Font(FAMILIA, Font.BOLD, 12).deriveFont(tam); }
    public static Font mono(float tam) { return new Font(MONO, Font.PLAIN, 12).deriveFont(tam); }
    public static Font monoNegrita(float tam) { return new Font(MONO, Font.BOLD, 12).deriveFont(tam); }

    // ---------- Colores ----------
    public static Color alfa(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    public static Color mezclar(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color aclarar(Color c, float t) { return mezclar(c, Color.WHITE, t); }
    public static Color oscurecer(Color c, float t) { return mezclar(c, Color.BLACK, t); }

    // ---------- Formato de números (estilo español: 802.874 y 2,50) ----------
    public static String num(long n) { return String.format(ES, "%,d", n); }
    public static String dec(double v, int decimales) { return String.format(ES, "%,." + decimales + "f", v); }

    // ---------- Dibujo ----------
    public static void calidad(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /** Texto centrado verticalmente dentro de una caja. */
    public static void texto(Graphics2D g, String s, int x, int y, int alto) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, x, y + (alto - fm.getHeight()) / 2 + fm.getAscent());
    }

    public static void textoCentrado(Graphics2D g, String s, int x, int y, int ancho, int alto) {
        FontMetrics fm = g.getFontMetrics();
        texto(g, s, x + (ancho - fm.stringWidth(s)) / 2, y, alto);
    }

    public static void textoDerecha(Graphics2D g, String s, int xDerecha, int y, int alto) {
        texto(g, s, xDerecha - g.getFontMetrics().stringWidth(s), y, alto);
    }

    // ---------- Componentes con estilo ----------
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new BarraUI());
        sp.getHorizontalScrollBar().setUI(new BarraUI());
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getHorizontalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /** Se llama una vez al arrancar: estilo de los globos de ayuda (tooltips). */
    public static void instalar() {
        UIManager.put("ToolTip.background", new ColorUIResource(TARJETA_ALT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXTO));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("ToolTip.font", new javax.swing.plaf.FontUIResource(f(12)));
    }

    /** Barra de desplazamiento fina y redondeada. */
    private static class BarraUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int o) { return vacio(); }
        @Override protected JButton createIncreaseButton(int o) { return vacio(); }

        private JButton vacio() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            g.setColor(isThumbRollover() || isDragging ? new Color(0x3A4D75) : new Color(0x2B3B5C));
            g.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 10, 10);
            g.dispose();
        }

        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(14, 14); }
    }
}
