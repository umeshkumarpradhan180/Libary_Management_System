import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ReturnBookPanel extends JPanel {

    public ReturnBookPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Return a Book");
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

        JButton returnButton = new JButton("Return Book");
        returnButton.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(returnButton, gbc);

        JLabel statusLabel = new JLabel(" ");
        gbc.gridy = 4;
        add(statusLabel, gbc);

        returnButton.addActionListener(e -> {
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
                conn.setAutoCommit(false);

                // find the most recent un-returned record for this book + borrower
                String findSql = "SELECT id FROM issued_books "
                        + "WHERE book_id = ? AND borrower_name = ? AND return_date IS NULL "
                        + "ORDER BY issue_date DESC LIMIT 1";
                PreparedStatement findStmt = conn.prepareStatement(findSql);
                findStmt.setInt(1, bookId);
                findStmt.setString(2, borrower);
                ResultSet rs = findStmt.executeQuery();

                if (!rs.next()) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("No matching un-returned record found.");
                    conn.rollback();
                    return;
                }

                int issueId = rs.getInt("id");

                String updateIssueSql = "UPDATE issued_books SET return_date = CURDATE() WHERE id = ?";
                PreparedStatement updateIssueStmt = conn.prepareStatement(updateIssueSql);
                updateIssueStmt.setInt(1, issueId);
                updateIssueStmt.executeUpdate();

                String updateBookSql = "UPDATE books SET available = available + 1 WHERE id = ?";
                PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
                updateBookStmt.setInt(1, bookId);
                updateBookStmt.executeUpdate();

                conn.commit();
                statusLabel.setForeground(new Color(0, 130, 0));
                statusLabel.setText("Book returned successfully!");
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
