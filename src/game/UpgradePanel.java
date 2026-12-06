package game;

import javax.swing.*;
import java.awt.*;

public class UpgradePanel extends JPanel {

    private final UpgradeType type;

    public UpgradePanel(UpgradeType type) {
        this.type = type;
        setOpaque(false);
        setPreferredSize(new Dimension(20, 20));
        setSize(20, 20);
    }

    public UpgradeType getType() { // panelin temsil ettigi upgrade turunu dondurur
        return type;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        switch (type) {
            case SPEED_BOOST -> g.setColor(Color.GREEN);
            case INVINCIBILITY -> g.setColor(Color.CYAN);
            case FREEZE_ENEMIES -> g.setColor(Color.MAGENTA);
        }
        g.fillOval(0, 0, getWidth(), getHeight());
    }
}
