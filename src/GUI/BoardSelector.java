package GUI;

import javax.swing.*;
import java.awt.*;

public class BoardSelector extends JFrame {

    public BoardSelector() {
        setTitle("Select Board Size");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(350, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        panel.setBackground(new Color(25, 25, 60));


        JLabel label = new JLabel("Please Select Board Size!!");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(Color.YELLOW);


        JButton smallButton = new JButton("Small");
        JButton mediumButton = new JButton("Medium");
        JButton largeButton = new JButton("Large");

        JButton[] buttons = { smallButton, mediumButton, largeButton };
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        for (JButton button : buttons) {// butonlar ortalanir yazi tipi ayarlanir atka plan rengi ve sabit boyut
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setFont(buttonFont);
            button.setFocusPainted(false);
            button.setBackground(new Color(60, 120, 200));
            button.setForeground(Color.WHITE);
            button.setPreferredSize(new Dimension(200, 40));
            button.setMaximumSize(new Dimension(200, 40));
        }

        panel.add(label);// butonlaar arasi bosluk
        panel.add(Box.createVerticalStrut(30));
        panel.add(smallButton);
        panel.add(Box.createVerticalStrut(20));
        panel.add(mediumButton);
        panel.add(Box.createVerticalStrut(20));
        panel.add(largeButton);

        add(panel);
        setVisible(true);

        smallButton.addActionListener(e -> {
            new GameWindow(15, 15); // tikladiginda 15 15 lik board acilir ve gw kapanir
            dispose();
        });

        mediumButton.addActionListener(e -> {
            new GameWindow(20, 20);
            dispose();
        });

        largeButton.addActionListener(e -> {
            new GameWindow(25, 25);
            dispose();
        });
    }
}
