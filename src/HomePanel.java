import javax.swing.*;
import java.awt.*;

/**
 * The dashboard. Has a top bar, a sidebar of section buttons,
 * and a content area that swaps panels using its own (nested) CardLayout.
 */
public class HomePanel extends JPanel {

    private final CardLayout contentLayout;
    private final JPanel contentPanel;

    public static final String ADD_BOOK = "ADD_BOOK";
    public static final String VIEW_BOOKS = "VIEW_BOOKS";
    public static final String SEARCH_BOOK = "SEARCH_BOOK";
    public static final String ISSUE_BOOK = "ISSUE_BOOK";
    public static final String RETURN_BOOK = "RETURN_BOOK";

    public HomePanel(MainApp app) {
        this(app, "User");
    }

    public HomePanel(MainApp app, String username) {
        setLayout(new BorderLayout());

        // ---- Top bar ----
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 60, 120));
        topBar.setPreferredSize(new Dimension(0, 50));

        JLabel welcomeLabel = new JLabel("  Welcome, " + username);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> app.showCard(MainApp.WELCOME));

        JPanel logoutWrap = new JPanel();
        logoutWrap.setOpaque(false);
        logoutWrap.add(logoutButton);

        topBar.add(welcomeLabel, BorderLayout.WEST);
        topBar.add(logoutWrap, BorderLayout.EAST);

        // ---- Sidebar ----
        JPanel sidebar = new JPanel(new GridLayout(5, 1, 0, 10));
        sidebar.setBackground(new Color(235, 245, 255));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton addBtn = new JButton("Add Book");
        JButton viewBtn = new JButton("View Books");
        JButton searchBtn = new JButton("Search Book");
        JButton issueBtn = new JButton("Issue Book");
        JButton returnBtn = new JButton("Return Book");

        for (JButton b : new JButton[]{addBtn, viewBtn, searchBtn, issueBtn, returnBtn}) {
            b.setFocusPainted(false);
            sidebar.add(b);
        }

        // ---- Content area (nested CardLayout, one card per section) ----
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.add(new AddBookPanel(), ADD_BOOK);
        contentPanel.add(new ViewBooksPanel(), VIEW_BOOKS);
        contentPanel.add(new SearchBookPanel(), SEARCH_BOOK);
        contentPanel.add(new IssueBookPanel(), ISSUE_BOOK);
        contentPanel.add(new ReturnBookPanel(), RETURN_BOOK);

        addBtn.addActionListener(e -> contentLayout.show(contentPanel, ADD_BOOK));
        viewBtn.addActionListener(e -> {
            // rebuild so the table reflects the latest data every time it's opened
            contentPanel.add(new ViewBooksPanel(), VIEW_BOOKS);
            contentLayout.show(contentPanel, VIEW_BOOKS);
        });
        searchBtn.addActionListener(e -> contentLayout.show(contentPanel, SEARCH_BOOK));
        issueBtn.addActionListener(e -> contentLayout.show(contentPanel, ISSUE_BOOK));
        returnBtn.addActionListener(e -> contentLayout.show(contentPanel, RETURN_BOOK));

        add(topBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }
}
