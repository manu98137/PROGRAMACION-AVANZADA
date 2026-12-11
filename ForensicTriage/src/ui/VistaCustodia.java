package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Pantalla "Cadena de custodia": una PILA (el último en entrar es el primero en salir). */
public class VistaCustodia extends JPanel {
    private final Modelo m;
    private final PanelScroll lista = new PanelScroll(null);

    public VistaCustodia(Modelo m) {
        this.m = m;
        setOpaque(false);
        setLayout(new BorderLayout());
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));

        Tarjeta t = new Tarjeta(Tema.MORADO);
        t.setLayout(new BorderLayout(0, 12));
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(Tema.etiqueta("Historial de acciones sobre las evidencias", Tema.fb(17), Tema.TEXTO));
        textos.add(Tema.etiqueta("Es como una pila de platos: la última acción apuntada (arriba) es la primera que se puede retirar.", Tema.f(12), Tema.APAGADO));
        BotonRedondo pop = new BotonRedondo("Retirar última acción (pop)", Tema.MORADO, BotonRedondo.Tipo.RELLENO);
        pop.addActionListener(e -> {
            if (!m.retirarUltimaAccion()) {
                Dialogos.aviso(this, "Pila vacía", "No hay ninguna acción que retirar: la pila está vacía.");
            }
        });
        cab.add(textos, BorderLayout.CENTER);
        cab.add(pop, BorderLayout.EAST);
        t.add(cab, BorderLayout.NORTH);
        t.add(Tema.scroll(lista), BorderLayout.CENTER);
        add(t, BorderLayout.CENTER);

        m.alCambiar(this::refrescar);
        refrescar();
    }

    private void refrescar() {
        lista.removeAll();
        List<String> acciones = m.custodia();
        if (acciones.isEmpty()) {
            JLabel vacio = Tema.etiqueta("La pila está vacía. Carga datos o edita evidencias y aparecerán aquí las acciones.", Tema.f(14), Tema.APAGADO);
            vacio.setBorder(BorderFactory.createEmptyBorder(14, 4, 0, 0));
            lista.add(vacio);
        }
        int n = acciones.size();
        for (int i = 0; i < n; i++) {
            lista.add(new Fila(n - i, acciones.get(i), i == 0));
            lista.add(Box.createVerticalStrut(8));
        }
        lista.revalidate();
        lista.repaint();
    }

    private static class Fila extends JComponent {
        private final int numero;
        private final String texto;
        private final boolean cima;

        Fila(int numero, String texto, boolean cima) {
            this.numero = numero;
            this.texto = texto;
            this.cima = cima;
            setPreferredSize(new Dimension(100, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(0f);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth(), h = getHeight();
            g.setColor(cima ? Tema.alfa(Tema.MORADO, 40) : Tema.TARJETA_ALT);
            g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g.setColor(cima ? Tema.alfa(Tema.MORADO, 170) : Tema.BORDE);
            g.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g.setFont(Tema.monoNegrita(14));
            g.setColor(cima ? Tema.aclarar(Tema.MORADO, 0.3f) : Tema.APAGADO);
            Tema.texto(g, String.format("%02d", numero), 16, 0, h);
            g.setFont(Tema.f(14));
            g.setColor(Tema.TEXTO);
            Tema.texto(g, texto, 58, 0, h);
            if (cima) {
                g.setFont(Tema.fb(11));
                int pw = g.getFontMetrics().stringWidth("CIMA") + 20;
                g.setColor(Tema.MORADO);
                g.fillRoundRect(w - pw - 14, (h - 22) / 2, pw, 22, 22, 22);
                g.setColor(Color.WHITE);
                Tema.textoCentrado(g, "CIMA", w - pw - 14, 0, pw, h);
            }
            g.dispose();
        }
    }
}
