package game;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.List;

public class EnemyThread extends Thread {

    private final java.util.List<UpgradePanel> activeUpgrades;
    private final JPanel boardPanel;
    private final EnemyPanel enemy;
    private final PlayerPanel player;
    private final List<EnemyThread> allEnemies;
    private int x, y;
    private final int tileSize;
    private final int maxCols;
    private final int maxRows;
    private final int[][] maze;
    private volatile boolean running = true;
    private final Random random = new Random();
    private volatile boolean paused = false;

    public EnemyThread(JPanel boardPanel, EnemyPanel enemy, int startX, int startY, int tileSize, int maxCols, int maxRows, java.util.List<UpgradePanel> activeUpgrades, PlayerPanel player, List<EnemyThread> allEnemies, int[][] maze) {
        this.boardPanel = boardPanel;
        this.enemy = enemy;
        this.x = startX;
        this.y = startY;
        this.tileSize = tileSize;
        this.maxCols = maxCols;
        this.maxRows = maxRows;
        this.activeUpgrades = activeUpgrades;
        this.player = player;
        this.allEnemies = allEnemies;
        this.maze = maze;
    }
    @Override
    public void run() {

        int upgradeCounter = 0;
        while (running) {
            if (paused) {
                try {
                    Thread.sleep(100); // duraklama yediyse enemy biraz bekler
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                continue;
            }

            try {
                Thread.sleep(800); // enemy hizi
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // 4tane yon var random olarak hareket eder yonleri karistirarak
            java.util.Collections.shuffle(java.util.Arrays.asList(directions));

            for (int[] dir : directions) {
                int dx = dir[0] * tileSize;
                int dy = dir[1] * tileSize;

                int newX = x + dx;
                int newY = y + dy;

                int col = newX / tileSize;
                int row = newY / tileSize;

                if (col >= 0 && col < maxCols && row >= 0 && row < maxRows &&
                        maze[row][col] == 0 && !isOccupied(newX, newY)) {

                    x = newX;
                    y = newY;
                    SwingUtilities.invokeLater(() -> enemy.setLocation(x, y));
                    break;  // yeni konum labirent disi degilse duvar degilse baska dusman da yoksa hareket eder
                }
            }
            upgradeCounter++;
            if (upgradeCounter >= 5) {
                upgradeCounter = 0;

                if (random.nextInt(4) == 0) { // her 5 hamlede bir yuzde 25 olasilikla upgrade birakir
                    UpgradeType[] types = UpgradeType.values();
                    UpgradeType selectedType = types[random.nextInt(types.length)];

                    UpgradePanel upgrade = new UpgradePanel(selectedType);
                    upgrade.setBounds(x, y, tileSize, tileSize);

                    activeUpgrades.add(upgrade);

                    SwingUtilities.invokeLater(() -> boardPanel.add(upgrade));
                }
            }


        }
        if (random.nextInt(5) == 0) { // thread bittiginde yuzde 20 sansla bir daha uprgade birakir
            UpgradeType[] types = UpgradeType.values();
            UpgradeType selectedType = types[random.nextInt(types.length)];

            UpgradePanel upgrade = new UpgradePanel(selectedType);
            int upgradeSize = 20;
            int offset = (tileSize - upgradeSize) / 2;

            upgrade.setBounds(x + offset, y + offset, upgradeSize, upgradeSize);

            activeUpgrades.add(upgrade);

            SwingUtilities.invokeLater(() -> boardPanel.add(upgrade));
        }
    }

    private boolean isOccupied(int newX, int newY) {
        for (EnemyThread other : allEnemies) { // dusmanlar o karede mi diye kontrol eder
            if (other == this) continue;
            if (other.getX() == newX && other.getY() == newY) {
                return true;
            }
        }
        return false;
    }
    public int getX() { return x; } // dusmanin konumunu verir bunlar
    public int getY() { return y; }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tileSize, tileSize);
    } // dusmanin kapsadigi alani verir
    public void pauseEnemy() {
        paused = true;
    } // durum kontrol methodlari
    public void resumeEnemy() {
        paused = false;
    }
    public void stopEnemy() {
        running = false;
    }
}
