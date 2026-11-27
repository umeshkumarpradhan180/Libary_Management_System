import javax.swing.*;
import java.awt.*;

public class WelcomePanel extends JPanel {

    public WelcomePanel(MainApp app) {
        setLayout(new BorderLayout());
        setBackground(new Color(235, 245, 255));

        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(30, 60, 120));

        JLabel subtitle = new JLabel("Manage books with ease", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(new Color(80, 80, 80));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        JButton startButton = new JButton("Get Started");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> app.showCard(MainApp.LOGIN));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);

        add(textPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(40, 20, 60, 20));
    }
}
