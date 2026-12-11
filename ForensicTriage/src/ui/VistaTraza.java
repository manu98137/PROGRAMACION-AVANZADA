package ui;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

/** Pantalla "Traza paso a paso": cada decisión del algoritmo, con colores para leerla mejor. */
public class VistaTraza extends JPanel {
    private final Modelo m;
    private final JLabel titulo = Tema.etiqueta(" ", Tema.fb(17), Tema.TEXTO);
    private final JTextPane texto = new JTextPane();

    public VistaTraza(Modelo m) {
        this.m = m;
        setOpaque(false);
        setLayout(new BorderLayout());

        texto.setEditable(false);
        texto.setFont(Tema.mono(13));
        texto.setBackground(new Color(0x0A101E));
        texto.setForeground(Tema.TEXTO);
        texto.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        texto.setCaretColor(new Color(0, 0, 0, 0));
        JScrollPane sp = Tema.scroll(texto);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(new Color(0x0A101E));

        JLabel leyenda = Tema.etiqueta("<html><span style='color:#34D399'>INCLUIR / COGER</span> &nbsp; "
                + "<span style='color:#8FA1BF'>DESCARTAR</span> &nbsp; <span style='color:#FBBF24'>PODA</span> (rama cortada) &nbsp; "
                + "<span style='color:#F87171'>SALTAR</span> &nbsp; <span style='color:#22D3EE'>NUEVO MEJOR</span></html>", Tema.f(12), Tema.APAGADO);

        Tarjeta t = new Tarjeta();
        t.setLayout(new BorderLayout(0, 10));
        JPanel cab = new JPanel(new GridLayout(2, 1, 0, 2));
        cab.setOpaque(false);
        cab.add(titulo);
        cab.add(leyenda);
        t.add(cab, BorderLayout.NORTH);
        t.add(sp, BorderLayout.CENTER);
        add(t, BorderLayout.CENTER);

        m.alCambiar(this::refrescar);
        refrescar();
    }

    private void refrescar() {
        String contenido = m.trazaTexto();
        titulo.setText(contenido.isEmpty() ? "Traza de ejecución" : "Traza · " + m.trazaTitulo());
        StyledDocument doc = texto.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());
            if (contenido.isEmpty()) {
                doc.insertString(0, "\n  Pulsa «Backtracking» o «Greedy» (arriba a la derecha) para ver aquí, línea a línea,\n  qué decide el algoritmo en cada paso.", estilo(Tema.APAGADO, false));
                return;
            }
            for (String linea : contenido.split("\n")) {
                doc.insertString(doc.getLength(), linea + "\n", estiloLinea(linea));
            }
            texto.setCaretPosition(0);
        } catch (BadLocationException ignorada) {
            // no puede ocurrir: solo insertamos al final del documento
        }
    }

    private AttributeSet estiloLinea(String l) {
        if (l.contains("NUEVO MEJOR")) return estilo(Tema.ACENTO, true);
        if (l.contains("INCLUIR") || l.contains("COGER")) return estilo(Tema.VERDE, false);
        if (l.contains("DESCARTAR")) return estilo(Tema.APAGADO, false);
        if (l.contains("PODA")) return estilo(Tema.AMBAR, false);
        if (l.contains("SALTAR")) return estilo(Tema.ROJO, false);
        if (l.startsWith("---") || l.startsWith("===")) return estilo(Tema.aclarar(Tema.AZUL, 0.3f), true);
        if (l.contains("Valor total")) return estilo(Tema.TEXTO, true);
        return estilo(Tema.TEXTO, false);
    }

    private AttributeSet estilo(Color c, boolean negrita) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setForeground(a, c);
        StyleConstants.setBold(a, negrita);
        return a;
    }
}
