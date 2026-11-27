import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddBookPanel extends JPanel {

    public AddBookPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Add a New Book");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(heading, gbc);
        gbc.gridwidth = 1;

        JTextField titleField = addRow(gbc, "Title:", 1);
        JTextField authorField = addRow(gbc, "Author:", 2);
        JTextField quantityField = addRow(gbc, "Quantity:", 3);

        JButton addButton = new JButton("Add Book");
        addButton.setFocusPainted(false);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(addButton, gbc);

        JLabel statusLabel = new JLabel(" ");
        gbc.gridy = 5;
        add(statusLabel, gbc);

        addButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String qtyText = quantityField.getText().trim();

            if (title.isEmpty() || author.isEmpty() || qtyText.isEmpty()) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Please fill in all fields.");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyText);
            } catch (NumberFormatException ex) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Quantity must be a whole number.");
                return;
            }

            String sql = "INSERT INTO books (title, author, quantity, available) VALUES (?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, title);
                stmt.setString(2, author);
                stmt.setInt(3, quantity);
                stmt.setInt(4, quantity); // every new copy starts out available

                stmt.executeUpdate();

                statusLabel.setForeground(new Color(0, 130, 0));
                statusLabel.setText("Book added successfully!");
                titleField.setText("");
                authorField.setText("");
                quantityField.setText("");

            } catch (SQLException ex) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Error adding book: " + ex.getMessage());
            }
        });
    }

    // Small helper so we don't repeat label+field code three times
    private JTextField addRow(GridBagConstraints gbc, String labelText, int row) {
        JLabel label = new JLabel(labelText);
        gbc.gridx = 0;
        gbc.gridy = row;
        add(label, gbc);

        JTextField field = new JTextField(15);
        gbc.gridx = 1;
        add(field, gbc);
        return field;
    }
}
