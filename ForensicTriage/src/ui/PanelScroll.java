package ui;

import javax.swing.*;
import java.awt.*;

/** Panel que se adapta al ancho de la ventana dentro de un JScrollPane (solo hace scroll vertical). */
public class PanelScroll extends JPanel implements Scrollable {
    public PanelScroll(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(40, r.height - 40); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
