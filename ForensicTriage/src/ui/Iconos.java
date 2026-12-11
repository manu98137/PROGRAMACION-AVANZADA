package ui;

import java.awt.*;

/** Iconos sencillos dibujados con código (así no hace falta ningún fichero de imagen). */
public final class Iconos {
    private Iconos() { }

    public static void dibujar(Graphics2D g0, String tipo, int x, int y, int s, Color c) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        g.translate(x, y);
        g.setColor(c);
        g.setStroke(new BasicStroke(Math.max(1.7f, s / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case "lista":
                for (int i = 0; i < 3; i++) {
                    int yy = (int) (s * (0.2 + 0.3 * i));
                    g.fillOval(0, yy - 2, 4, 4);
                    g.drawLine((int) (s * 0.3), yy, s, yy);
                }
                break;
            case "barras":
                g.fillRoundRect((int) (s * .05), (int) (s * .50), (int) (s * .24), (int) (s * .50), 4, 4);
                g.fillRoundRect((int) (s * .38), (int) (s * .10), (int) (s * .24), (int) (s * .90), 4, 4);
                g.fillRoundRect((int) (s * .71), (int) (s * .32), (int) (s * .24), (int) (s * .68), 4, 4);
                break;
            case "traza":
                g.drawPolyline(new int[]{(int) (s * .08), (int) (s * .42), (int) (s * .08)},
                        new int[]{(int) (s * .16), (int) (s * .44), (int) (s * .72)}, 3);
                g.drawLine((int) (s * .52), (int) (s * .82), s, (int) (s * .82));
                break;
            case "buscar":
                g.drawOval(1, 1, (int) (s * .64), (int) (s * .64));
                g.drawLine((int) (s * .60), (int) (s * .60), s - 1, s - 1);
                break;
            case "pila":
                for (int i = 0; i < 3; i++) {
                    g.drawRoundRect(1, (int) (s * (0.04 + 0.32 * i)), s - 2, (int) (s * .24), 5, 5);
                }
                break;
            default:
                break;
        }
        g.dispose();
    }
}
