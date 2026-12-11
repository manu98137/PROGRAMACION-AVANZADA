package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Caja de texto oscura con esquinas redondeadas; el borde se ilumina al escribir en ella. */
public class CampoTexto extends JTextField {
    public CampoTexto(String texto, int columnas) {
        super(texto, columnas);
        setOpaque(false);
        setFont(Tema.f(14));
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.ACENTO);
        setSelectionColor(Tema.alfa(Tema.ACENTO, 90));
        setSelectedTextColor(Tema.TEXTO);
        setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        g.setColor(Tema.CAMPO);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g.setColor(hasFocus() ? Tema.ACENTO : Tema.BORDE);
        g.setStroke(new BasicStroke(hasFocus() ? 1.6f : 1f));
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g.dispose();
        super.paintComponent(g0);
    }
}
