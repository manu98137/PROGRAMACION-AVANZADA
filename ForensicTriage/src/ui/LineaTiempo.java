package ui;

import modelo.Evidencia;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Dibuja el "tiempo disponible" como una barra larga. Cada evidencia elegida es un bloque cuyo ancho
 * es lo que cuesta analizarla. Se ve de un vistazo cuánto del límite aprovecha cada algoritmo.
 */
public class LineaTiempo extends JPanel {
    private int limite;
    private List<Evidencia> bt, gr;
    private double prog = 1;
    private Timer anim;
    private final List<Rectangle> zonas = new ArrayList<>();
    private final List<Evidencia> zonasEv = new ArrayList<>();

    public LineaTiempo() {
        setOpaque(false);
        setPreferredSize(new Dimension(300, 190));
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setDatos(int limite, List<Evidencia> bt, List<Evidencia> gr) {
        this.limite = limite;
        this.bt = bt;
        this.gr = gr;
        if (anim != null) anim.stop();
        prog = 0;
        anim = Animacion.correr(1000, p -> { prog = p; repaint(); });
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (int i = zonas.size() - 1; i >= 0; i--) {
            if (zonas.get(i).contains(e.getPoint())) {
                Evidencia ev = zonasEv.get(i);
                return "<html><b>" + ev.getId() + "</b> · " + ev.getNombre() + "<br>" + ev.getTiempoMin()
                        + " min · valor " + ev.getValorProbatorio() + "</html>";
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        zonas.clear();
        zonasEv.clear();
        int w = getWidth();
        int etiquetaW = 112, x0 = etiquetaW + 8, bw = w - x0 - 6, alto = 46;
        fila(g, "Backtracking", Tema.AZUL, bt, 6, x0, bw, alto);
        fila(g, "Greedy", Tema.NARANJA, gr, 6 + alto + 24, x0, bw, alto);

        // regla: 0 ... límite
        int yr = 6 + 2 * (alto + 24) - 8;
        g.setFont(Tema.f(11));
        g.setColor(Tema.APAGADO);
        Tema.texto(g, "0 min", x0, yr, 16);
        Tema.textoDerecha(g, limite + " min (límite)", x0 + bw, yr, 16);
        g.dispose();
    }

    private void fila(Graphics2D g, String nombre, Color color, List<Evidencia> lista, int y, int x0, int bw, int alto) {
        g.setFont(Tema.fb(14));
        g.setColor(color);
        Tema.texto(g, nombre, 0, y, alto);

        g.setColor(Tema.CAMPO);
        g.fillRoundRect(x0, y, bw, alto, 14, 14);
        g.setColor(Tema.BORDE);
        g.drawRoundRect(x0, y, bw, alto, 14, 14);

        if (lista == null) {
            g.setFont(Tema.f(12));
            g.setColor(Tema.APAGADO);
            Tema.texto(g, "Sin ejecutar todavía", x0 + 14, y, alto);
            return;
        }
        if (limite <= 0) {
            g.setFont(Tema.f(12));
            g.setColor(Tema.APAGADO);
            Tema.texto(g, "Sin tiempo disponible", x0 + 14, y, alto);
            return;
        }

        Shape clipOriginal = g.getClip();
        g.clipRect(x0, y - 2, (int) Math.round(bw * prog) + 2, alto + 4);
        int acumulado = 0;
        int i = 0;
        for (Evidencia e : lista) {
            int sx = x0 + (int) Math.round((double) acumulado / limite * bw);
            int sw = Math.max(2, (int) Math.round((double) e.getTiempoMin() / limite * bw));
            Color c = i % 2 == 0 ? color : Tema.aclarar(color, 0.22f);
            g.setPaint(new GradientPaint(0, y, Tema.aclarar(c, 0.20f), 0, y + alto, Tema.oscurecer(c, 0.12f)));
            g.fillRoundRect(sx + 1, y + 3, sw - 2, alto - 6, 10, 10);
            zonas.add(new Rectangle(sx, y, sw, alto));
            zonasEv.add(e);
            g.setFont(Tema.fb(11));
            g.setColor(Color.WHITE);
            String id = e.getId();
            if (g.getFontMetrics().stringWidth(id) + 6 < sw) Tema.textoCentrado(g, id, sx, y, sw, alto);
            else {
                String corto = id.replaceAll("^[^0-9]*", "");
                if (g.getFontMetrics().stringWidth(corto) + 4 < sw) Tema.textoCentrado(g, corto, sx, y, sw, alto);
            }
            acumulado += e.getTiempoMin();
            i++;
        }
        g.setClip(clipOriginal);

        int libre = limite - acumulado;
        int sxLibre = x0 + (int) Math.round((double) acumulado / limite * bw);
        g.setFont(Tema.f(12));
        g.setColor(Tema.APAGADO);
        String txt = libre > 0 ? "libre: " + libre + " min" : "tiempo agotado";
        if (bw - (sxLibre - x0) > g.getFontMetrics().stringWidth(txt) + 20 && prog > 0.95) {
            Tema.textoDerecha(g, txt, x0 + bw - 10, y, alto);
        }
    }
}
