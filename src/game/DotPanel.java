package game;

import javax.swing.*;
import java.awt.*;

public class DotPanel extends JPanel {

    public DotPanel() {
        setOpaque(false);
        setSize(8, 8);
        setPreferredSize(new Dimension(8, 8));
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.YELLOW);
        g.fillOval(0, 0, getWidth(), getHeight());
    }
}
