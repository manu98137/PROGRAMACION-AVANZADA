package ui;

import javax.swing.*;
import java.awt.*;

/** Tarjeta pequeña con un título y un número grande (por ejemplo: "EVIDENCIAS · 24"). */
public class Kpi extends Tarjeta {
    private final JLabel valor = Tema.etiqueta("—", Tema.fb(26), Tema.TEXTO);
    private final JLabel pie = Tema.etiqueta(" ", Tema.f(12), Tema.APAGADO);

    public Kpi(String titulo, Color acento) {
        super(acento);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        add(Tema.etiqueta(titulo.toUpperCase(), Tema.fb(11), Tema.APAGADO));
        add(Box.createVerticalStrut(4));
        add(valor);
        add(pie);
    }

    public void set(String v, String p) {
        valor.setText(v);
        pie.setText(p);
    }
}
