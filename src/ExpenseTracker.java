import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ExpenseTracker extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private Connection connection;
    private JPanel mainPanel;
    private JScrollPane tableScrollPane;

    public ExpenseTracker() {
        setTitle("Expense Tracker");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        connectToDatabase();
        loadExpenses();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Amount", "Category", "Date"}, 0);
        table = new JTable(model);
        tableScrollPane = new JScrollPane(table);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Expense");
        JButton editButton = new JButton("Edit Expense");
        JButton deleteButton = new JButton("Delete Expense");
        JButton manageCategoriesButton = new JButton("Manage Categories");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(manageCategoriesButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> openExpenseDialog(null));
        editButton.addActionListener(e -> editSelectedExpense());
        deleteButton.addActionListener(e -> deleteSelectedExpense());
        manageCategoriesButton.addActionListener(e -> openCategoryManager());

        // Apply vibrant theme
        applyVibrantTheme();
    }

    private void applyVibrantTheme() {
        Color backgroundColor = new Color(255, 204, 153);
        Color foregroundColor = Color.BLACK;
        Color buttonColor = new Color(255, 102, 102);
        Color tableBackground = new Color(255, 255, 204);
        Color tableForeground = Color.BLACK;

        mainPanel.setBackground(backgroundColor);
        table.setBackground(tableBackground);
        table.setForeground(tableForeground);
        tableScrollPane.getViewport().setBackground(tableBackground);
        getContentPane().setBackground(backgroundColor);

        for (Component c : mainPanel.getComponents()) {
            if (c instanceof JPanel) {
                c.setBackground(backgroundColor);
            }
            if (c instanceof JButton) {
                c.setBackground(buttonColor);
                c.setForeground(foregroundColor);
            }
        }

        SwingUtilities.updateComponentTreeUI(this);
    }

    private void connectToDatabase() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:expenses.db");
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS expenses (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "amount REAL, " +
                        "category TEXT, " +
                        "date TEXT)");

                stmt.execute("CREATE TABLE IF NOT EXISTS categories (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT UNIQUE)");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to connect to database: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadExpenses() {
        model.setRowCount(0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM expenses")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getString("date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load expenses: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openExpenseDialog(Integer expenseId) {
        new AddExpenseDialog(this, connection, expenseId).setVisible(true);
    }

    private void editSelectedExpense() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int expenseId = (int) model.getValueAt(selectedRow, 0);
        new EditExpenseDialog(this, connection, expenseId).setVisible(true);
    }

    private void deleteSelectedExpense() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int expenseId = (int) model.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this expense?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("DELETE FROM expenses WHERE id = " + expenseId);
                loadExpenses();
                JOptionPane.showMessageDialog(this, "Expense deleted successfully.");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Failed to delete expense: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openCategoryManager() {
        new ManageCategoriesDialog(this, connection).setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExpenseTracker tracker = new ExpenseTracker();
            tracker.applyVibrantTheme(); // Move theme application here
            tracker.setVisible(true);
        });
    }
    
}
