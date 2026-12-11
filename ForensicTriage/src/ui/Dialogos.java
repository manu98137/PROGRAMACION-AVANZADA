package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

/** Ventanas emergentes con el mismo estilo oscuro que el resto de la aplicación. */
public final class Dialogos {
    private Dialogos() { }

    public static void aviso(Component padre, String titulo, String mensaje) {
        mostrar(padre, titulo, texto(mensaje), "Entendido", null, null, Tema.ACENTO);
    }

    public static boolean confirmar(Component padre, String titulo, String mensaje) {
        return mostrar(padre, titulo, texto(mensaje), "Sí, continuar", "Cancelar", null, Tema.AZUL);
    }

    /** Formulario con filas "etiqueta + campo". El validador devuelve un texto de error, o null si todo está bien. */
    public static boolean formulario(Component padre, String titulo, String[] etiquetas, JComponent[] campos,
                                     Supplier<String> validador, String textoOk) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 14);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < etiquetas.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(Tema.etiqueta(etiquetas[i], Tema.f(13), Tema.APAGADO), c);
            c.gridx = 1;
            c.weightx = 1;
            c.insets = new Insets(5, 0, 5, 0);
            c.fill = GridBagConstraints.HORIZONTAL;
            campos[i].setPreferredSize(new Dimension(230, campos[i].getPreferredSize().height));
            p.add(campos[i], c);
            c.insets = new Insets(5, 0, 5, 14);
        }
        return mostrar(padre, titulo, p, textoOk, "Cancelar", validador, Tema.VERDE);
    }

    private static JComponent texto(String mensaje) {
        String html = "<html><div style='width:330px'>" + mensaje.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</div></html>";
        return Tema.etiqueta(html, Tema.f(14), Tema.TEXTO);
    }

    private static boolean mostrar(Component padre, String titulo, JComponent contenido, String ok, String cancelar,
                                   Supplier<String> validador, Color colorOk) {
        Window ventana = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        JDialog d = new JDialog(ventana, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        boolean[] resultado = {false};

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Tema.TARJETA);
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE, 1),
                BorderFactory.createEmptyBorder(22, 26, 20, 26)));
        raiz.add(Tema.etiqueta(titulo, Tema.fb(19), Tema.TEXTO), BorderLayout.NORTH);
        raiz.add(contenido, BorderLayout.CENTER);

        JLabel error = Tema.etiqueta(" ", Tema.f(13), Tema.ROJO);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        if (cancelar != null) {
            BotonRedondo bc = new BotonRedondo(cancelar, Tema.APAGADO, BotonRedondo.Tipo.CONTORNO);
            bc.addActionListener(e -> d.dispose());
            botones.add(bc);
        }
        BotonRedondo bok = new BotonRedondo(ok, colorOk, BotonRedondo.Tipo.RELLENO);
        bok.addActionListener(e -> {
            String fallo = validador == null ? null : validador.get();
            if (fallo != null) {
                error.setText(fallo);
                d.pack();
                return;
            }
            resultado[0] = true;
            d.dispose();
        });
        botones.add(bok);

        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);
        pie.add(error, BorderLayout.NORTH);
        pie.add(botones, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);

        d.setContentPane(raiz);
        d.getRootPane().setDefaultButton(bok);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        d.setLocationRelativeTo(ventana);
        d.setVisible(true);
        return resultado[0];
    }
}
