import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ManageCategoriesDialog extends JDialog {
    private JTextField categoryField;
    private JButton addButton, deleteButton;
    private JList<String> categoryList;
    private DefaultListModel<String> listModel;
    private Connection connection;

    public ManageCategoriesDialog(ExpenseTracker parent, Connection connection) {
        super(parent, "Manage Categories", true);
        this.connection = connection;

        setLayout(new BorderLayout());
        setSize(400, 300);
        setLocationRelativeTo(parent);

        listModel = new DefaultListModel<>();
        categoryList = new JList<>(listModel);
        loadCategories();

        add(new JScrollPane(categoryList), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        categoryField = new JTextField(15);
        addButton = new JButton("Add");
        deleteButton = new JButton("Delete");

        panel.add(categoryField);
        panel.add(addButton);
        panel.add(deleteButton);

        add(panel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCategory());
        deleteButton.addActionListener(e -> deleteCategory());
    }

    private void loadCategories() {
        listModel.clear();
        try (PreparedStatement stmt = connection.prepareStatement("SELECT name FROM categories");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                listModel.addElement(rs.getString("name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load categories: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCategory() {
        String category = categoryField.getText().trim();
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a category name.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement("INSERT INTO categories (name) VALUES (?)")) {
            stmt.setString(1, category);
            stmt.executeUpdate();
            listModel.addElement(category);
            categoryField.setText("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to add category: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCategory() {
        String selectedCategory = categoryList.getSelectedValue();
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Select a category to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM categories WHERE name = ?")) {
            stmt.setString(1, selectedCategory);
            stmt.executeUpdate();
            listModel.removeElement(selectedCategory);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to delete category: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
