package game;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class PlayerPanel extends JPanel {

    private BufferedImage[] frames;
    private int currentFrame = 0;

    public PlayerPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(64, 64));
        setSize(64, 64);
        loadFrames();
        startAnimationThread();
    }

    private void loadFrames() {
        frames = new BufferedImage[3];
        try {
            frames[0] = ImageIO.read(new File("assets/pacman_0.png"));
            frames[1] = ImageIO.read(new File("assets/pacman_1.png"));
            frames[2] = ImageIO.read(new File("assets/pacman_2.png"));
        } catch (Exception e) {
            System.err.println("Error");
            e.printStackTrace();
        }
    }
    private void startAnimationThread() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(150);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                currentFrame = (currentFrame + 1) % frames.length; // cf artar ve tekrar basa doner
                repaint(); // panel yeniden cizilir
            }
        }).start();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (frames != null && frames[currentFrame] != null) {
            g.drawImage(frames[currentFrame], 0, 0, getWidth(), getHeight(), null);
        }
    }
}
