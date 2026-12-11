package app;

import ui.PanelRaiz;

import javax.swing.*;
import java.awt.*;

/** ForensicTriage - Ventana principal. Ejecuta esta clase para abrir la aplicación gráfica. */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        super("ForensicTriage · Priorizador forense de evidencias");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new PanelRaiz());
        setSize(1340, 860);
        setMinimumSize(new Dimension(1200, 740));
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        // Texto más suave en pantalla
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) {
            // si falla se usa el aspecto por defecto de Java
        }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
