package ui;

import javax.swing.Timer;
import java.util.function.DoubleConsumer;

/** Pequeño ayudante para animaciones: llama a "progreso" con un valor que va de 0 a 1 de forma suave. */
public final class Animacion {
    private Animacion() { }

    public static Timer correr(int milisegundos, DoubleConsumer progreso) {
        long inicio = System.nanoTime();
        Timer t = new Timer(15, null);
        t.addActionListener(e -> {
            double x = Math.min(1.0, (System.nanoTime() - inicio) / 1e6 / milisegundos);
            progreso.accept(1 - Math.pow(1 - x, 3)); // "ease out": empieza rápido y frena al final
            if (x >= 1) t.stop();
        });
        t.start();
        return t;
    }
}
