package ui;

import javax.swing.*;
import java.awt.*;

/** Botón con esquinas redondeadas, degradado y efecto al pasar el ratón. */
public class BotonRedondo extends JButton {
    public enum Tipo { RELLENO, CONTORNO, SUAVE }

    private final Color color;
    private final Tipo tipo;

    public BotonRedondo(String texto, Color color, Tipo tipo) {
        super(texto);
        this.color = color;
        this.tipo = tipo;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setFont(Tema.fb(13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) return super.getPreferredSize();
        return new Dimension(getFontMetrics(getFont()).stringWidth(getText()) + 36, 38);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        boolean hover = getModel().isRollover();
        boolean press = getModel().isPressed();
        int w = getWidth(), h = getHeight();
        Color base = isEnabled() ? color : Tema.APAGADO.darker();
        Color texto;
        if (tipo == Tipo.RELLENO) {
            Color arriba = Tema.aclarar(base, hover ? 0.22f : 0.10f);
            Color abajo = press ? Tema.oscurecer(base, 0.25f) : Tema.oscurecer(base, 0.08f);
            g.setPaint(new GradientPaint(0, 0, arriba, 0, h, abajo));
            g.fillRoundRect(0, 0, w, h, 14, 14);
            texto = Color.WHITE;
        } else if (tipo == Tipo.CONTORNO) {
            g.setColor(Tema.alfa(base, hover ? 45 : 0));
            g.fillRoundRect(0, 0, w, h, 14, 14);
            g.setColor(Tema.alfa(base, hover ? 255 : 170));
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            texto = hover ? Tema.aclarar(base, 0.2f) : base;
        } else {
            g.setColor(Tema.alfa(base, hover ? 70 : 34));
            g.fillRoundRect(0, 0, w, h, 14, 14);
            texto = Tema.aclarar(base, 0.15f);
        }
        g.setFont(getFont());
        g.setColor(texto);
        Tema.textoCentrado(g, getText(), 0, press ? 1 : 0, w, h);
        g.dispose();
    }
}
