import javax.swing.*;
import java.awt.*;

/**
 * The main window. Holds a CardLayout with three "cards":
 * Welcome -> Login -> Home. Only one is visible at a time.
 */
public class MainApp extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel cardPanel;

    public static final String WELCOME = "WELCOME";
    public static final String LOGIN = "LOGIN";
    public static final String HOME = "HOME";

    public MainApp() {
        setTitle("Library Management System");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on screen
        setResizable(false);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        cardPanel.add(new WelcomePanel(this), WELCOME);
        cardPanel.add(new LoginPanel(this), LOGIN);
        cardPanel.add(new HomePanel(this), HOME); // placeholder, replaced after login

        add(cardPanel);
        showCard(WELCOME);
    }

    // Switch which top-level page (Welcome / Login / Home) is showing
    public void showCard(String cardName) {
        cardLayout.show(cardPanel, cardName);
    }

    // Called right after a successful login so the Home page can
    // greet the actual logged-in user.
    public void goToHome(String username) {
        cardPanel.add(new HomePanel(this, username), HOME);
        showCard(HOME);
    }

    public static void main(String[] args) {
        // Swing GUIs must be built and updated on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
