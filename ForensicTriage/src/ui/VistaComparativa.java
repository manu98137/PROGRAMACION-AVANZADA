package ui;

import modelo.Evidencia;
import modelo.ResultadoTriaje;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.util.List;

/** Pantalla "Comparativa": enfrenta el algoritmo exacto (Backtracking) con la heurística (Greedy). */
public class VistaComparativa extends JPanel {
    private final Modelo m;
    private final CardLayout cartas = new CardLayout();
    private final TarjetaAlgoritmo cBT = new TarjetaAlgoritmo("Backtracking", "Exacto · garantiza la mejor solución posible", Tema.AZUL);
    private final TarjetaAlgoritmo cGR = new TarjetaAlgoritmo("Greedy", "Heurística · rápido, pero sin garantía de óptimo", Tema.NARANJA);
    private final Banner banner = new Banner();
    private final LineaTiempo linea = new LineaTiempo();
    private final GraficoBarras gValor = new GraficoBarras(false, 0);
    private final GraficoBarras gOps = new GraficoBarras(true, 0);
    private final GraficoBarras gMs = new GraficoBarras(true, 3);

    public VistaComparativa(Modelo m) {
        this.m = m;
        setOpaque(false);
        setLayout(cartas);
        add(vacio(), "vacio");
        add(Tema.scroll(datos()), "datos");
        m.alCambiar(this::refrescar);
        refrescar();
    }

    private JPanel vacio() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel t = Tema.etiqueta("Todavía no hay resultados", Tema.fb(22), Tema.TEXTO);
        JLabel s = Tema.etiqueta("Carga unas evidencias y pulsa «Comparar ambos» (arriba a la derecha).", Tema.f(14), Tema.APAGADO);
        t.setAlignmentX(0.5f);
        s.setAlignmentX(0.5f);
        c.add(t);
        c.add(Box.createVerticalStrut(8));
        c.add(s);
        p.add(c);
        return p;
    }

    private JPanel datos() {
        PanelScroll p = new PanelScroll(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 14, 0);

        JPanel fila1 = new JPanel(new GridLayout(1, 2, 14, 0));
        fila1.setOpaque(false);
        fila1.add(cBT);
        fila1.add(cGR);
        c.gridy = 0;
        p.add(fila1, c);

        c.gridy = 1;
        p.add(banner, c);

        Tarjeta tiempo = new Tarjeta();
        tiempo.setLayout(new BorderLayout(0, 6));
        JPanel cab = new JPanel(new GridLayout(2, 1));
        cab.setOpaque(false);
        cab.add(Tema.etiqueta("Cómo aprovecha cada algoritmo el tiempo disponible", Tema.fb(16), Tema.TEXTO));
        cab.add(Tema.etiqueta("Cada bloque es una evidencia y su ancho es lo que cuesta analizarla. Pasa el ratón por encima para ver los detalles.", Tema.f(12), Tema.APAGADO));
        tiempo.add(cab, BorderLayout.NORTH);
        tiempo.add(linea, BorderLayout.CENTER);
        c.gridy = 2;
        p.add(tiempo, c);

        JPanel graficos = new JPanel(new GridLayout(1, 3, 14, 0));
        graficos.setOpaque(false);
        graficos.add(tarjetaGrafico("Valor probatorio conseguido", "más alto = mejor", gValor));
        graficos.add(tarjetaGrafico("Operaciones realizadas", "escala logarítmica · más bajo = más rápido", gOps));
        graficos.add(tarjetaGrafico("Tiempo de ejecución (ms)", "escala logarítmica · más bajo = más rápido", gMs));
        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(graficos, c);
        return p;
    }

    private Tarjeta tarjetaGrafico(String titulo, String sub, GraficoBarras g) {
        Tarjeta t = new Tarjeta();
        t.setLayout(new BorderLayout(0, 6));
        JPanel cab = new JPanel(new GridLayout(2, 1));
        cab.setOpaque(false);
        cab.add(Tema.etiqueta(titulo, Tema.fb(15), Tema.TEXTO));
        cab.add(Tema.etiqueta(sub, Tema.f(12), Tema.APAGADO));
        g.setPreferredSize(new Dimension(200, 230));
        t.add(cab, BorderLayout.NORTH);
        t.add(g, BorderLayout.CENTER);
        return t;
    }

    private void refrescar() {
        ResultadoTriaje bt = m.resBT(), gr = m.resGR();
        boolean hay = bt != null || gr != null;
        cartas.show(this, hay ? "datos" : "vacio");
        if (!hay) return;

        cBT.mostrar(bt, m.limite());
        cGR.mostrar(gr, m.limite());
        linea.setDatos(m.limite(), bt == null ? null : bt.getSeleccionadas(), gr == null ? null : gr.getSeleccionadas());
        gValor.setDatos(bt == null ? null : (double) bt.getValorTotal(), gr == null ? null : (double) gr.getValorTotal());
        gOps.setDatos(bt == null ? null : (double) bt.getOperaciones(), gr == null ? null : (double) gr.getOperaciones());
        gMs.setDatos(bt == null ? null : bt.getTiempoEjecucionMs(), gr == null ? null : gr.getTiempoEjecucionMs());

        if (bt == null || gr == null) {
            banner.set(Tema.ACENTO, "Falta ejecutar " + (bt == null ? "Backtracking" : "Greedy") + " para poder comparar",
                    "Pulsa «Comparar ambos» y verás aquí la conclusión.");
            return;
        }
        int dif = bt.getValorTotal() - gr.getValorTotal();
        double veces = (double) bt.getOperaciones() / Math.max(1, gr.getOperaciones());
        String ops = veces >= 1.5
                ? "Greedy necesita " + Tema.num(Math.round(veces)) + " veces menos operaciones (" + Tema.num(gr.getOperaciones()) + " frente a " + Tema.num(bt.getOperaciones()) + ")."
                : "En este caso las operaciones de ambos son parecidas (" + Tema.num(gr.getOperaciones()) + " y " + Tema.num(bt.getOperaciones()) + ").";
        if (dif == 0) {
            banner.set(Tema.VERDE, "Empate en calidad: Greedy también ha encontrado la solución óptima", ops);
        } else {
            double pct = bt.getValorTotal() > 0 ? 100.0 * dif / bt.getValorTotal() : 0;
            banner.set(Tema.AMBAR, "Greedy se queda " + dif + " puntos por debajo del óptimo (" + Tema.dec(pct, 1) + " % menos valor)",
                    ops + " Backtracking garantiza lo mejor posible; Greedy no.");
        }
    }

    /** Tarjeta grande con el resultado de un algoritmo. */
    private static class TarjetaAlgoritmo extends Tarjeta {
        private final JLabel valor;
        private final JLabel lTiempo = dato(), lOps = dato(), lMs = dato(), lN = dato();
        private Timer anim;

        TarjetaAlgoritmo(String nombre, String sub, Color color) {
            super(color);
            valor = Tema.etiqueta("—", Tema.fb(54), Tema.aclarar(color, 0.18f));
            setLayout(new BorderLayout(0, 10));

            JPanel cab = new JPanel(new GridLayout(2, 1));
            cab.setOpaque(false);
            cab.add(Tema.etiqueta(nombre, Tema.fb(21), Tema.TEXTO));
            cab.add(Tema.etiqueta(sub, Tema.f(12), Tema.APAGADO));

            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            centro.add(valor);
            centro.add(Tema.etiqueta("VALOR PROBATORIO TOTAL", Tema.fb(11), Tema.APAGADO));

            JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
            stats.setOpaque(false);
            stats.add(mini("Tiempo usado", lTiempo));
            stats.add(mini("Elegidas", lN));
            stats.add(mini("Operaciones", lOps));
            stats.add(mini("Ejecución", lMs));

            add(cab, BorderLayout.NORTH);
            add(centro, BorderLayout.CENTER);
            add(stats, BorderLayout.SOUTH);
        }

        private static JLabel dato() { return Tema.etiqueta("—", Tema.fb(15), Tema.TEXTO); }

        private static JPanel mini(String titulo, JLabel valor) {
            JPanel p = new JPanel();
            p.setOpaque(false);
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.add(Tema.etiqueta(titulo.toUpperCase(), Tema.fb(10), Tema.APAGADO));
            p.add(Box.createVerticalStrut(2));
            p.add(valor);
            return p;
        }

        void mostrar(ResultadoTriaje r, int limite) {
            if (anim != null) anim.stop();
            if (r == null) {
                valor.setText("—");
                lTiempo.setText("—");
                lN.setText("—");
                lOps.setText("—");
                lMs.setText("—");
                return;
            }
            int objetivo = r.getValorTotal();
            anim = Animacion.correr(900, p -> valor.setText(String.valueOf(Math.round(objetivo * p))));
            lTiempo.setText(r.getTiempoTotal() + " / " + limite + " min");
            lN.setText(r.getSeleccionadas().size() + " evidencias");
            lOps.setText(Tema.num(r.getOperaciones()));
            double ms = r.getTiempoEjecucionMs();
            lMs.setText(ms < 0.001 ? "< 0,001 ms" : Tema.dec(ms, ms < 1 ? 3 : 2) + " ms");
        }
    }
}
