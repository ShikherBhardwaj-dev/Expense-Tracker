import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;

public class AddExpenseDialog extends JDialog {
    private JTextField nameField, amountField, dateField;
    private JComboBox<String> categoryBox;
    private JButton saveButton, cancelButton;
    private Connection connection;
    private ExpenseTracker parent;

    public AddExpenseDialog(ExpenseTracker parent, Connection connection, Integer expenseId) {
        super(parent, "Add Expense", true);
        this.parent = parent;
        this.connection = connection;

        setLayout(new GridLayout(5, 2, 10, 10));
        setSize(400, 300);
        setLocationRelativeTo(parent);

        add(new JLabel("Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Amount:"));
        amountField = new JTextField();
        add(amountField);

        add(new JLabel("Category:"));
        categoryBox = new JComboBox<>();
        loadCategories();
        add(categoryBox);

        add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField();
        add(dateField);

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel);

        saveButton.addActionListener(this::saveExpense);
        cancelButton.addActionListener(e -> dispose());
    }

    private void loadCategories() {
        try (var stmt = connection.prepareStatement("SELECT name FROM categories");
             var rs = stmt.executeQuery()) {
            while (rs.next()) {
                categoryBox.addItem(rs.getString("name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load categories: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveExpense(ActionEvent event) {
        String name = nameField.getText();
        String amount = amountField.getText();
        String category = (String) categoryBox.getSelectedItem();
        String date = dateField.getText();

        if (name.isEmpty() || amount.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT INTO expenses (name, amount, category, date) VALUES (?, ?, ?, ?)")) {
            stmt.setString(1, name);
            stmt.setDouble(2, Double.parseDouble(amount));
            stmt.setString(3, category);
            stmt.setString(4, date);
            
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Expense added successfully.");
            
            parent.loadExpenses();
            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to add expense: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
