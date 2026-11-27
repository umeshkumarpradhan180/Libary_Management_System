import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class IssueBookPanel extends JPanel {

    public IssueBookPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Issue a Book");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(heading, gbc);
        gbc.gridwidth = 1;

        JLabel idLabel = new JLabel("Book ID:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(idLabel, gbc);
        JTextField idField = new JTextField(15);
        gbc.gridx = 1;
        add(idField, gbc);

        JLabel borrowerLabel = new JLabel("Borrower Name:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(borrowerLabel, gbc);
        JTextField borrowerField = new JTextField(15);
        gbc.gridx = 1;
        add(borrowerField, gbc);

        JButton issueButton = new JButton("Issue Book");
        issueButton.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(issueButton, gbc);

        JLabel statusLabel = new JLabel(" ");
        gbc.gridy = 4;
        add(statusLabel, gbc);

        issueButton.addActionListener(e -> {
            String idText = idField.getText().trim();
            String borrower = borrowerField.getText().trim();

            if (idText.isEmpty() || borrower.isEmpty()) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please fill in all fields.");
                return;
            }

            int bookId;
            try {
                bookId = Integer.parseInt(idText);
            } catch (NumberFormatException ex) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Book ID must be a number.");
                return;
            }

            Connection conn = null;
            try {
                conn = DBConnection.getConnection();
                conn.setAutoCommit(false); // start a transaction so both updates succeed together

                String checkSql = "SELECT available FROM books WHERE id = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("No book found with that ID.");
                    conn.rollback();
                    return;
                }

                int available = rs.getInt("available");
                if (available <= 0) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("No copies available right now.");
                    conn.rollback();
                    return;
                }

                String updateSql = "UPDATE books SET available = available - 1 WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();

                String insertSql = "INSERT INTO issued_books (book_id, borrower_name, issue_date) "
                        + "VALUES (?, ?, CURDATE())";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, bookId);
                insertStmt.setString(2, borrower);
                insertStmt.executeUpdate();

                conn.commit();
                statusLabel.setForeground(new Color(0, 130, 0));
                statusLabel.setText("Book issued successfully!");
                idField.setText("");
                borrowerField.setText("");

            } catch (SQLException ex) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Error: " + ex.getMessage());
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ignored) {
                    }
                }
            }
        });
    }
}
