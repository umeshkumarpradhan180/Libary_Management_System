import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SearchBookPanel extends JPanel {

    public SearchBookPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel label = new JLabel("Search by title or author:");
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        searchButton.setFocusPainted(false);
        topPanel.add(label);
        topPanel.add(searchField);
        topPanel.add(searchButton);

        String[] columns = {"ID", "Title", "Author", "Quantity", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        searchButton.addActionListener(e -> {
            model.setRowCount(0); // clear previous results
            String keyword = "%" + searchField.getText().trim() + "%";
            String sql = "SELECT id, title, author, quantity, available FROM books "
                    + "WHERE title LIKE ? OR author LIKE ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, keyword);
                stmt.setString(2, keyword);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("quantity"),
                            rs.getInt("available")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Search failed: " + ex.getMessage());
            }
        });
    }
}
