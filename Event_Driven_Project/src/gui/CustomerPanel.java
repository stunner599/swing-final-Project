package gui;

import components.CustomButton;
import components.RoundedPanel;
import database.DatabaseManager;
import events.CustomerActionListener;
import model.Customer;
import utils.AccessibilityUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerPanel extends JPanel {
    private static final Color BLUE = new Color(43, 104, 196);
    private static final Color BACKGROUND = new Color(243, 246, 250);
    private static final Color TEXT = new Color(39, 52, 69);
    private static final Color MUTED = new Color(112, 126, 143);

    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JLabel statusLabel = new JLabel("Loading customer records...");
    private final DatabaseManager databaseManager = new DatabaseManager();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Customer name", "Phone", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public CustomerPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(26, 30, 28, 30));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("CUSTOMERS");
        eyebrow.setForeground(BLUE);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel title = new JLabel("Customer management");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setBorder(new EmptyBorder(6, 0, 0, 0));
        JLabel subtitle = new JLabel("Keep customer contact details organized for your store.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));
        header.add(eyebrow);
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(createFormCard(), BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        refreshCustomers();
    }

    private JPanel createFormCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel formTitle = new JLabel("Add a customer");
        formTitle.setForeground(TEXT);
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        card.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
        fields.setOpaque(false);
        fields.add(fieldGroup("FULL NAME", nameField, "Customer's name"));
        fields.add(fieldGroup("PHONE", phoneField, "Phone number"));
        fields.add(fieldGroup("EMAIL (OPTIONAL)", emailField, "name@example.com"));
        card.add(fields, BorderLayout.CENTER);

        CustomButton addButton = new CustomButton("Add customer");
        addButton.addActionListener(new CustomerActionListener(this));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel fieldGroup(String labelText, JTextField field, String hint) {
        JPanel group = new JPanel(new BorderLayout(0, 7));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(216, 225, 235)),
                new EmptyBorder(9, 10, 9, 10)));
        AccessibilityUtil.describe(field, labelText, hint);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JPanel createTableCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Customer directory");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        heading.add(title, BorderLayout.WEST);
        heading.add(statusLabel, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(new Color(234, 238, 243));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        AccessibilityUtil.describe(table, "Customer directory", "Customer contact details saved in the database.");
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void addCustomerFromForm() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            showMessage("Enter the customer's name and phone number.", "Missing information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showMessage("Enter a valid email address, or leave the email field blank.",
                    "Invalid email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            databaseManager.addCustomer(new Customer(name, phone, email));
            nameField.setText("");
            phoneField.setText("");
            emailField.setText("");
            refreshCustomers();
            statusLabel.setForeground(new Color(34, 125, 83));
            statusLabel.setText("Customer saved");
            nameField.requestFocusInWindow();
        } catch (SQLException exception) {
            statusLabel.setForeground(new Color(173, 73, 58));
            statusLabel.setText("Database unavailable");
            showMessage("The customer could not be saved. Check the database connection and customers table.\n\nDetails: "
                    + exception.getMessage(), "Unable to save customer", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCustomers() {
        try {
            List<Customer> customers = databaseManager.getAllCustomers();
            tableModel.setRowCount(0);
            for (Customer customer : customers) {
                tableModel.addRow(new Object[]{customer.getFullName(), customer.getPhone(),
                        customer.getEmail().isEmpty() ? "—" : customer.getEmail()});
            }
            statusLabel.setForeground(MUTED);
            statusLabel.setText(customers.size() + " customers");
        } catch (SQLException exception) {
            tableModel.setRowCount(0);
            statusLabel.setForeground(new Color(173, 73, 58));
            statusLabel.setText("Database unavailable");
            statusLabel.setToolTipText("Check XAMPP MariaDB, the JDBC driver, and resources/database.sql.");
        }
    }

    private void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    private JPanel whiteCard() {
        return new RoundedPanel(new BorderLayout(), Color.WHITE, 18);
    }
}
