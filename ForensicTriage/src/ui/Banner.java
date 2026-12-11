package ui;

import javax.swing.*;
import java.awt.*;

/** Franja de color con un mensaje importante (conclusión, resultado de búsqueda...). */
public class Banner extends JPanel {
    private Color color = Tema.ACENTO;
    private final JLabel titulo = Tema.etiqueta(" ", Tema.fb(16), Tema.TEXTO);
    private final JLabel detalle = Tema.etiqueta(" ", Tema.f(13), Tema.APAGADO);

    public Banner() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        add(titulo);
        add(Box.createVerticalStrut(3));
        add(detalle);
    }

    public void set(Color c, String t, String d) {
        color = c;
        titulo.setForeground(Tema.aclarar(c, 0.30f));
        titulo.setText(t);
        detalle.setText(d);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        g.setColor(Tema.alfa(color, 32));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g.setColor(Tema.alfa(color, 150));
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g.dispose();
    }
}
