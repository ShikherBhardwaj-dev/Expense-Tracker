import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class CategoryManager extends JFrame {

    private JTextField categoryField;
    private JList<String> categoryList;
    private DefaultListModel<String> listModel;

    private static final String DB_URL = "jdbc:sqlite:expenses.db";

    public CategoryManager() {
        initUI();
        loadCategories();
    }

    private void initUI() {
        setTitle("Manage Categories");
        setSize(400, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new FlowLayout());

        // Field for new category
        categoryField = new JTextField(20);
        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");

        // Category list
        listModel = new DefaultListModel<>();
        categoryList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(categoryList);

        // Adding components
        inputPanel.add(new JLabel("New Category:"));
        inputPanel.add(categoryField);
        inputPanel.add(addButton);
        inputPanel.add(deleteButton);

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addCategory());
        deleteButton.addActionListener(e -> deleteCategory());

        setVisible(true);
    }

    // Load categories from the database into the JList
    private void loadCategories() {
        listModel.clear();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM categories")) {

            while (rs.next()) {
                listModel.addElement(rs.getString("name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add a new category
    private void addCategory() {
        String newCategory = categoryField.getText().trim();

        if (newCategory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category name cannot be empty", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO categories (name) VALUES (?)")) {

            pstmt.setString(1, newCategory);
            pstmt.executeUpdate();
            loadCategories();
            categoryField.setText("");
            JOptionPane.showMessageDialog(this, "Category added successfully!");

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                JOptionPane.showMessageDialog(this, "Category already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                e.printStackTrace();
            }
        }
    }

    // Delete the selected category
    private void deleteCategory() {
        String selectedCategory = categoryList.getSelectedValue();
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Select a category to delete", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this category?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM categories WHERE name = ?")) {

            pstmt.setString(1, selectedCategory);
            pstmt.executeUpdate();
            loadCategories();
            JOptionPane.showMessageDialog(this, "Category deleted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
