package ui;

import modelo.Evidencia;

import java.awt.*;
import java.util.List;

/** Dibuja la búsqueda binaria: una fila por paso, con la zona que sigue "viva" y la casilla del medio. */
public class VisorBusqueda extends PanelScroll {
    private static final int FILA = 46;
    private Modelo.Busqueda b;

    public VisorBusqueda() {
        super(null);
    }

    public void setDatos(Modelo.Busqueda b) {
        this.b = b;
        setPreferredSize(new Dimension(100, b == null ? 120 : 14 + b.pasos.size() * FILA));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        if (b == null) {
            g.setFont(Tema.f(14));
            g.setColor(Tema.APAGADO);
            Tema.texto(g, "Aquí aparecerán los pasos de la búsqueda.", 6, 20, 24);
            g.dispose();
            return;
        }
        List<Evidencia> lista = b.ordenada;
        int n = lista.size();
        int izqX = 150;
        int cw = Math.max(22, (getWidth() - izqX - 12) / Math.max(1, n));

        for (int k = 0; k < b.pasos.size(); k++) {
            int[] p = b.pasos.get(k);
            int y = 10 + k * FILA;
            g.setFont(Tema.fb(14));
            g.setColor(Tema.TEXTO);
            Tema.texto(g, "Paso " + (k + 1), 6, y - 2, 18);
            g.setFont(Tema.f(11));
            g.setColor(Tema.APAGADO);
            Tema.texto(g, "izq " + p[0] + " · der " + p[1] + " · medio " + p[2], 6, y + 16, 14);

            for (int i = 0; i < n; i++) {
                int x = izqX + i * cw;
                String id = lista.get(i).getId();
                boolean dentro = i >= p[0] && i <= p[1];
                boolean medio = i == p[2];
                boolean acierto = medio && id.equalsIgnoreCase(b.id);
                Color relleno, borde, letra;
                if (medio) {
                    relleno = acierto ? Tema.VERDE : Tema.ACENTO;
                    borde = Tema.aclarar(relleno, 0.3f);
                    letra = new Color(0x06101F);
                } else if (dentro) {
                    relleno = Tema.alfa(Tema.ACENTO, 38);
                    borde = Tema.alfa(Tema.ACENTO, 120);
                    letra = Tema.TEXTO;
                } else {
                    relleno = new Color(0x0F1729);
                    borde = new Color(0x17223A);
                    letra = new Color(0x3C4C6B);
                }
                g.setColor(relleno);
                g.fillRoundRect(x + 1, y, cw - 3, 30, 9, 9);
                g.setColor(borde);
                g.drawRoundRect(x + 1, y, cw - 3, 30, 9, 9);
                g.setFont(medio ? Tema.fb(11) : Tema.f(11));
                g.setColor(letra);
                String txt = cw >= 40 ? id : id.replaceAll("^[^0-9]*", "");
                Tema.textoCentrado(g, txt, x + 1, y, cw - 3, 30);
            }
        }
        g.dispose();
    }
}
