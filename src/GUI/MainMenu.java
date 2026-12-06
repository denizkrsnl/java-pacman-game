package GUI;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Pacman - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        mainPanel.setBackground(Color.YELLOW);

        JLabel titleLabel = new JLabel("PAC-MAN");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 50));
        titleLabel.setForeground(Color.BLUE);

        Font buttonFont = new Font("Comic Sans MS", Font.BOLD, 24);
        JButton newGameButton = new JButton("New Game");
        JButton highScoresButton = new JButton("High Scores");
        JButton exitButton = new JButton("Exit");

        JButton[] buttons = { newGameButton, highScoresButton, exitButton };
        for (JButton button : buttons) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setFont(buttonFont);
            button.setFocusPainted(false);
            button.setBackground(Color.RED);
            button.setForeground(Color.BLACK);
            button.setPreferredSize(new Dimension(220, 60));
            button.setMaximumSize(new Dimension(220, 60));
        }


        mainPanel.add(titleLabel);// arasindaki bosluklar
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(newGameButton);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(highScoresButton);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(exitButton);

        exitButton.addActionListener(e -> System.exit(0));
        newGameButton.addActionListener(e -> {
            new BoardSelector();
            dispose();
        });
        highScoresButton.addActionListener(e -> {
            new HighScoresWindow();
        });

        add(mainPanel);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    } // program baslar baslamaz main menu acilir
}
