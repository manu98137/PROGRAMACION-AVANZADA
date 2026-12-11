package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.List;

/** Campo numérico con botones − y +. Solo acepta enteros dentro de [min, max]. */
public class CampoNumero extends JPanel {
    private final int min, max, paso;
    private int valor;
    private final CampoTexto texto;
    private final List<Runnable> oyentes = new ArrayList<>();

    public CampoNumero(int valor, int min, int max, int paso) {
        this.min = min;
        this.max = max;
        this.paso = paso;
        this.valor = Math.max(min, Math.min(max, valor));
        setOpaque(false);
        setLayout(new BorderLayout(6, 0));

        texto = new CampoTexto(String.valueOf(this.valor), 5);
        texto.setHorizontalAlignment(JTextField.CENTER);
        texto.setFont(Tema.fb(15));
        texto.addActionListener(e -> confirmar());
        texto.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { confirmar(); }
        });

        add(pequeno("−", -paso), BorderLayout.WEST);
        add(texto, BorderLayout.CENTER);
        add(pequeno("+", paso), BorderLayout.EAST);
    }

    private BotonRedondo pequeno(String s, int delta) {
        BotonRedondo b = new BotonRedondo(s, Tema.ACENTO, BotonRedondo.Tipo.SUAVE);
        b.setFont(Tema.fb(18));
        b.setPreferredSize(new Dimension(38, 38));
        b.addActionListener(e -> setValor(valor + delta));
        return b;
    }

    private void confirmar() {
        try {
            setValor(Integer.parseInt(texto.getText().trim()));
        } catch (NumberFormatException ex) {
            texto.setText(String.valueOf(valor)); // si no es un número, se vuelve al valor anterior
        }
    }

    public int getValor() { return valor; }

    /** Cambia el valor (respetando min y max) y avisa a los oyentes solo si realmente cambió. */
    public void setValor(int v) {
        int nuevo = Math.max(min, Math.min(max, v));
        texto.setText(String.valueOf(nuevo));
        if (nuevo != valor) {
            valor = nuevo;
            oyentes.forEach(Runnable::run);
        }
    }

    public void alCambiar(Runnable r) { oyentes.add(r); }
}
