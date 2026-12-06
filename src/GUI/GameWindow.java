package GUI;

import game.Timer;
import game.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Iterator;





public class GameWindow extends JFrame {

    private Timer timerThread;

    private int moveStep = TILE_SIZE;
    private int lives = 3;
    private boolean isInvincible = false;

    private int rows;
    private int cols;

    private int score = 0;

    private JLabel scoreLabel;
    private JLabel livesLabel;
    private JLabel timerLabel;

    private static final int TILE_SIZE = 32;
    private JPanel boardPanel;
    private PlayerPanel player;

    private int playerX = 0;
    private int playerY = 0;

    private int[][] maze;

    private boolean gameEnded = false;

    private java.util.List<EnemyThread> enemyThreads = new java.util.ArrayList<>();

    private java.util.List<UpgradePanel> upgrades = new ArrayList<>();



    public GameWindow(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        setTitle("Pacman Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

         maze = MazeMap.getMaze(cols, rows);

        int width = Math.max(400, cols * TILE_SIZE + 40);
        int height = Math.max(300, rows * TILE_SIZE + 100);
        setSize(width, height);
        setLocationRelativeTo(null);


        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 10)); // skorcanzaman gostergesi ust kisimdaki
        infoPanel.setBackground(new Color(30, 30, 30));

        Font infoFont = new Font("Arial", Font.BOLD, 16);
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(infoFont);

        livesLabel = new JLabel("Lives: 3");
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setFont(infoFont);

        timerLabel = new JLabel("Time: 0");
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setFont(infoFont);

        infoPanel.add(scoreLabel);
        infoPanel.add(livesLabel);
        infoPanel.add(timerLabel);


        boardPanel = new JPanel(null);
        boardPanel.setLayout(null);
        boardPanel.setPreferredSize(new Dimension(cols * TILE_SIZE, rows * TILE_SIZE));
        boardPanel.setBackground(Color.BLACK);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (maze[row][col] == 1) {
                    JPanel wall = new JPanel();
                    wall.setBackground(Color.BLUE);
                    wall.setBounds(col * 32, row * 32, 32, 32);
                    boardPanel.add(wall);
                } // labirenti yaratio 1 olan yerlere duvar ekliyor
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();


        player = new PlayerPanel();
        playerX = cols / 2 * TILE_SIZE;
        playerY = rows / 2 * TILE_SIZE;
        player.setBounds(playerX, playerY, TILE_SIZE, TILE_SIZE);
        boardPanel.add(player);  // oyuncu ekranin ortasina yerlestiriliyor

        setupKeyBindings();
        placeDots(); // nokta ekleniyo


        setLayout(new BorderLayout());
        add(infoPanel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        for (int i = 0; i < 2; i++) {
            EnemyPanel enemy = new EnemyPanel();// rastgele 2 dusman olusturukuyor ve ayri threadlerde calistirilir
            int startX = (int)(Math.random() * cols) * TILE_SIZE;
            int startY = (int)(Math.random() * rows) * TILE_SIZE;

            enemy.setBounds(startX, startY, TILE_SIZE, TILE_SIZE);
            boardPanel.add(enemy);

            EnemyThread thread = new EnemyThread(boardPanel, enemy, startX, startY, TILE_SIZE, cols, rows, upgrades, player, enemyThreads, maze);
            enemyThreads.add(thread);
            thread.start();
        }

        timerThread = new Timer(seconds -> {
            SwingUtilities.invokeLater(() -> timerLabel.setText("Time: " + seconds));
        }); // her saniye guncelleme yapar time kisminda
        timerThread.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (timerThread != null) {
                    timerThread.stopTimer(); // pencere kapandiginda zamanliyici da durur
                }
            }
        });
// carpismalarin threadleri her 100ms de bir kontrol edilir
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                SwingUtilities.invokeLater(() -> checkEnemyCollision());
            }
        }).start();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                SwingUtilities.invokeLater(() -> checkUpgradeCollision());
            }
        }).start();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                SwingUtilities.invokeLater(() -> checkDotCollision());
            }
        }).start();

        boardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "exitGame");

        boardPanel.getActionMap().put("exitGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                endGame();
            }
        }); // esc bastiginda oyun kapanir


        setVisible(true);

    }
    private void checkUpgradeCollision() {
        score += 5;
        scoreLabel.setText("Score: " + score);
        Rectangle playerBounds = player.getBounds();

        Iterator<UpgradePanel> iterator = upgrades.iterator();
        while (iterator.hasNext()) {
            UpgradePanel upgrade = iterator.next();

            if (playerBounds.intersects(upgrade.getBounds())) { // carptigi zaman upgrade olacaklar
                UpgradeType type = upgrade.getType(); // turunu alir
                boardPanel.remove(upgrade); // ekrandan sil
                iterator.remove();// listeden sil
                boardPanel.repaint();// ekrandan tamamen temizle

                applyUpgradeEffect(type);// etkisini uygula
            }
        }
    }

    private java.util.List<DotPanel> dotList = new ArrayList<>();

    private void placeDots() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (maze[row][col] == 0) {
                    DotPanel dot = new DotPanel();

                    int x = col * TILE_SIZE + TILE_SIZE / 2 - 4;
                    int y = row * TILE_SIZE + TILE_SIZE / 2 - 4;

                    dot.setLocation(x, y);
                    dot.setSize(8, 8);

                    boardPanel.add(dot);
                    boardPanel.setComponentZOrder(dot, 0);
                    dotList.add(dot);
                }
            }
        }
    }
    private void checkDotCollision() { // carptiginda skor artar ve yemis olarak gozukur
        Rectangle playerBounds = player.getBounds();

        Iterator<DotPanel> iterator = dotList.iterator();
        while (iterator.hasNext()) {
            DotPanel dot = iterator.next();
            if (playerBounds.intersects(dot.getBounds())) {
                boardPanel.remove(dot);
                iterator.remove();
                boardPanel.repaint();

                score += 10;
                scoreLabel.setText("Score: " + score);
            }
        }
    }


    private void checkEnemyCollision() {
        if (isInvincible) return;

        Rectangle playerBounds = player.getBounds();

        for (EnemyThread et : enemyThreads) { // carpistiginda can azalt
            Rectangle enemyBounds = et.getBounds();
            if (playerBounds.intersects(enemyBounds)) {
                lives--;
                livesLabel.setText("Lives: " + lives);

                isInvincible = true; // carpistiktan sonra 2 saniye yenilmezlik ver
                new Thread(() -> {
                    try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                    isInvincible = false;
                }).start();

                if (lives <= 0) {// can bittiginde oyun da biter
                    endGame();
                }

                break;
            }
        }
    }



    private void applyUpgradeEffect(UpgradeType type) { // harketi yuzde 50 artar ve bes saniye surer
        switch (type) {
            case SPEED_BOOST -> {
                moveStep = (int)(TILE_SIZE * 1.5);
                new Thread(() -> {
                    try { Thread.sleep(5000); } catch (InterruptedException e) {}
                    moveStep = TILE_SIZE;
                }).start();
            }

            case INVINCIBILITY -> {
                isInvincible = true;
                player.setBackground(Color.YELLOW);
                new Thread(() -> {
                    try { Thread.sleep(5000); } catch (InterruptedException e) {}
                    isInvincible = false;
                }).start();
            }

            case FREEZE_ENEMIES -> {
                for (EnemyThread et : enemyThreads) {
                    et.pauseEnemy();
                }

                new Thread(() -> { // 3saniye boyunca dusmanlari durdurur
                    try { Thread.sleep(3000); } catch (InterruptedException e) {}
                    for (EnemyThread et : enemyThreads) {
                        et.resumeEnemy();
                    }
                }).start();
            }
        }
    }

    private void endGame() {
        if (gameEnded) return;
        gameEnded = true;
        String name = JOptionPane.showInputDialog(this, "Game Over!\nEnter your name for the high score:");
        if (name != null && !name.isBlank()) {
            logic.ScoreManager.addScore(name.trim(), score);
        }
        new MainMenu();
        dispose();
    }


    private void setupKeyBindings() {
        InputMap inputMap = boardPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = boardPanel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("UP"), "moveUp");
        inputMap.put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
        inputMap.put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
        inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");

        actionMap.put("moveUp", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                movePlayer(0, -TILE_SIZE);
            }
        });
        actionMap.put("moveDown", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                movePlayer(0, TILE_SIZE);
            }
        });
        actionMap.put("moveLeft", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                movePlayer(-TILE_SIZE, 0);
            }
        });
        actionMap.put("moveRight", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                movePlayer(TILE_SIZE, 0);
            }
        });
    }


    private void movePlayer(int dx, int dy) {
        int newX = playerX + (dx / TILE_SIZE) * moveStep;
        int newY = playerY + (dy / TILE_SIZE) * moveStep;

        if (newX >= 0 && newX < cols * TILE_SIZE &&// harita disina cikma engellenir
                newY >= 0 && newY < rows * TILE_SIZE) {
            playerX = newX;
            playerY = newY;
            if (maze[newY / 32][newX / 32] == 0) { // duvar kontrolu
                player.setLocation(newX, newY);
            }
        }
    }
}
