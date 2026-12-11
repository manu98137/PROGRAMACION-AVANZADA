package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Panel con esquinas redondeadas y borde fino. Con "acento" lleva una franja de color arriba. */
public class Tarjeta extends JPanel {
    private final Color acento;

    public Tarjeta() { this(null); }

    public Tarjeta(Color acento) {
        this.acento = acento;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 20, 20);
        g.setColor(Tema.TARJETA);
        g.fill(forma);
        if (acento != null) {
            g.setClip(forma);
            g.setPaint(new GradientPaint(0, 0, acento, getWidth(), 0, Tema.alfa(acento, 40)));
            g.fillRect(0, 0, getWidth(), 4);
            g.setClip(null);
        }
        g.setColor(Tema.BORDE);
        g.draw(forma);
        g.dispose();
    }
}
