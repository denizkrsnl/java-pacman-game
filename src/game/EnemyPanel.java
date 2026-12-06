package game;

import javax.swing.*;
import java.awt.*;

public class EnemyPanel extends JPanel {

    public EnemyPanel() {
        setOpaque(false); // arka plani seffaf yapiyo
        setPreferredSize(new Dimension(32, 32));
        setSize(32, 32);
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // arka plani temizler onceki cizimleri siler
        g.setColor(Color.RED);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
