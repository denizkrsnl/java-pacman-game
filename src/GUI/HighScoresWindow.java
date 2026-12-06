package GUI;

import logic.HighScoreEntry;
import logic.ScoreManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HighScoresWindow extends JFrame {

    private DefaultListModel<String> listModel;

    public HighScoresWindow() {
        setTitle("High Scores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(350, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        listModel = new DefaultListModel<>(); // listeyi hazirlar
        refreshScoreList();

        JList<String> scoreList = new JList<>(listModel);
        scoreList.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(scoreList);//uzun olursa kaydirabilirsin
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");

        clearButton.setPreferredSize(new Dimension(100, 30));
        exitButton.setPreferredSize(new Dimension(100, 30));

        clearButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to clear all high scores?",
                    "Confirm Clear",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                ScoreManager.saveScores(new java.util.ArrayList<>());
                refreshScoreList();
            }
        });

        exitButton.addActionListener(e -> {
            new MainMenu();
            dispose();
        });

        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void refreshScoreList() {
        listModel.clear();// once listeyi temizle
        List<HighScoreEntry> scores = ScoreManager.loadScores();// skorlari al
        for (HighScoreEntry entry : scores) {
            listModel.addElement(entry.toString()); // her skoru listeye ekle
        }
    }
}

