package ui;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;

/** Gráfico de dos barras (Backtracking azul, Greedy naranja) que "crece" al aparecer. */
public class GraficoBarras extends JPanel {
    private final boolean log;      // escala logarítmica: sirve cuando un valor es muchísimo mayor que el otro
    private final int decimales;
    private Double a, b;
    private double prog = 1;
    private Timer anim;

    public GraficoBarras(boolean log, int decimales) {
        this.log = log;
        this.decimales = decimales;
        setOpaque(false);
    }

    public void setDatos(Double a, Double b) {
        this.a = a;
        this.b = b;
        if (anim != null) anim.stop();
        prog = 0;
        anim = Animacion.correr(900, p -> { prog = p; repaint(); });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        int w = getWidth(), h = getHeight();
        int base = h - 30, tope = 30, alto = base - tope;

        g.setStroke(new BasicStroke(1f));
        g.setColor(Tema.alfa(Tema.BORDE, 140));
        for (int i = 0; i <= 3; i++) {
            int y = base - alto * i / 3;
            g.drawLine(6, y, w - 6, y);
        }

        double max = Math.max(a == null ? 0 : a, b == null ? 0 : b);
        barra(g, a, max, w / 4, base, alto, w, Tema.AZUL, "Backtracking");
        barra(g, b, max, 3 * w / 4, base, alto, w, Tema.NARANJA, "Greedy");
        g.dispose();
    }

    private void barra(Graphics2D g, Double v, double max, int cx, int base, int alto, int w, Color color, String nombre) {
        g.setFont(Tema.f(12));
        g.setColor(Tema.APAGADO);
        Tema.textoCentrado(g, nombre, cx - 60, base + 6, 120, 18);
        if (v == null) return;

        double escala = max <= 0 ? 0 : (log ? Math.log10(v + 1) / Math.log10(max + 1) : v / max);
        int bw = Math.min(84, w / 4);
        int hh = (int) Math.round(escala * alto * prog);
        if (v > 0) hh = Math.max(hh, (int) (5 * prog));

        Shape clip = g.getClip();
        g.setClip(0, 0, w, base);
        g.setPaint(new GradientPaint(0, base - hh, Tema.aclarar(color, 0.28f), 0, base, Tema.oscurecer(color, 0.10f)));
        g.fillRoundRect(cx - bw / 2, base - hh, bw, hh + 14, 14, 14);
        g.setClip(clip);

        double mostrado = log ? v : v * prog;
        g.setFont(Tema.fb(14));
        g.setColor(Tema.TEXTO);
        Tema.textoCentrado(g, Tema.dec(mostrado, decimales), cx - 70, base - hh - 26, 140, 20);
    }
}
