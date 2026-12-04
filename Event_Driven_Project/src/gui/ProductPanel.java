package gui;

import components.CustomButton;
import components.RoundedPanel;
import database.DatabaseManager;
import events.ProductActionListener;
import model.Product;
import utils.AccessibilityUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ProductPanel extends JPanel {
    private static final Color BLUE = new Color(43, 104, 196);
    private static final Color BACKGROUND = new Color(243, 246, 250);
    private static final Color TEXT = new Color(39, 52, 69);
    private static final Color MUTED = new Color(112, 126, 143);

    private final JTextField nameField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final JTextField searchField = new JTextField();
    private TableRowSorter<DefaultTableModel> sorter;
    private final JLabel statusLabel = new JLabel("Connecting to product catalog...");
    private final DatabaseManager databaseManager = new DatabaseManager();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Product name", "Category", "Unit price", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ProductPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(26, 30, 28, 30));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("INVENTORY");
        eyebrow.setForeground(BLUE);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel title = new JLabel("Product management");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setBorder(new EmptyBorder(6, 0, 0, 0));
        JLabel subtitle = new JLabel("Add products and keep your store catalog up to date.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));
        header.add(eyebrow);
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(createFormCard(), BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refreshProducts();
    }

    private JPanel createFormCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel formTitle = new JLabel("Add a product");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        formTitle.setForeground(TEXT);
        card.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 4, 12, 0));
        fields.setOpaque(false);
        fields.add(fieldGroup("PRODUCT NAME", nameField, "e.g. Rice, 5 kg"));
        fields.add(fieldGroup("CATEGORY", categoryField, "e.g. Groceries"));
        fields.add(fieldGroup("UNIT PRICE", priceField, "e.g. 25.00"));
        fields.add(fieldGroup("STOCK QUANTITY", stockField, "e.g. 40"));
        card.add(fields, BorderLayout.CENTER);

        CustomButton addButton = new CustomButton("＋  Add product");
        addButton.addActionListener(new ProductActionListener(this));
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
        field.setToolTipText(hint);
        AccessibilityUtil.describe(field, labelText, hint);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JPanel createTableCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel tableHeader = new JPanel(new BorderLayout(0, 12));
        tableHeader.setOpaque(false);
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Product catalog");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        heading.add(title, BorderLayout.WEST);
        heading.add(statusLabel, BorderLayout.EAST);
        tableHeader.add(heading, BorderLayout.NORTH);

        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setToolTipText("Filter products by name or category");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(216, 225, 235)),
                new EmptyBorder(8, 10, 8, 10)));
        AccessibilityUtil.describe(searchField, "Filter product catalog", "Type a product name or category to filter the table.");
        tools.add(searchField, BorderLayout.CENTER);
        CustomButton refreshButton = new CustomButton("Refresh", BLUE);
        refreshButton.addActionListener(event -> refreshProducts());
        tools.add(refreshButton, BorderLayout.EAST);
        tableHeader.add(tools, BorderLayout.CENTER);
        card.add(tableHeader, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        sorter = new TableRowSorter<DefaultTableModel>(tableModel);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String query = searchField.getText().trim();
                sorter.setRowFilter(query.isEmpty() ? null
                        : RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
            }

            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilter();
            }
        });
        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(new Color(234, 238, 243));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(229, 239, 252));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        AccessibilityUtil.describe(table, "Product catalog", "Products saved in the store database. Double-click a row for details.");
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    int row = table.rowAtPoint(event.getPoint());
                    if (row >= 0) {
                        showMessage("Product: " + tableModel.getValueAt(row, 0)
                                + "\nCategory: " + tableModel.getValueAt(row, 1)
                                + "\nUnit price: " + tableModel.getValueAt(row, 2)
                                + "\nStock: " + tableModel.getValueAt(row, 3),
                                "Product details", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 241)));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel whiteCard() {
        return new RoundedPanel(new BorderLayout(), Color.WHITE, 18);
    }

    public void addProductFromForm() {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            showMessage("Please fill in all fields.", "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);
            if (price < 0 || stock < 0) {
                showMessage("Price and stock must be zero or greater.", "Check product values", JOptionPane.WARNING_MESSAGE);
                return;
            }

            databaseManager.addProduct(new Product(name, category, price, stock));
            clearForm();
            refreshProducts();
            nameField.requestFocusInWindow();
            statusLabel.setForeground(new Color(34, 125, 83));
            statusLabel.setText("Product saved to database");
        } catch (NumberFormatException exception) {
            showMessage("Enter a valid price and a whole number for stock.", "Invalid product values", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException exception) {
            statusLabel.setForeground(new Color(173, 73, 58));
            statusLabel.setText("Database unavailable");
            showMessage("The product could not be saved. Check that MariaDB is running, the database script has been run, and MariaDB Connector/J is on the classpath.\n\nDetails: " + exception.getMessage(),
                    "Unable to save product", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshProducts() {
        try {
            List<Product> products = databaseManager.getAllProducts();
            tableModel.setRowCount(0);
            NumberFormat money = NumberFormat.getNumberInstance(Locale.US);
            money.setMinimumFractionDigits(2);
            money.setMaximumFractionDigits(2);
            for (Product product : products) {
                tableModel.addRow(new Object[]{
                        product.getProductName(),
                        product.getCategory(),
                        money.format(product.getPrice()),
                        product.getStockQuantity()
                });
            }
            statusLabel.setForeground(MUTED);
            statusLabel.setText(products.size() + " products in catalog");
        } catch (SQLException exception) {
            tableModel.setRowCount(0);
            statusLabel.setForeground(new Color(173, 73, 58));
            statusLabel.setText("Database unavailable");
            statusLabel.setToolTipText("Start MariaDB, run resources/database.sql, and add MariaDB Connector/J to the classpath.");
        }
    }

    private void clearForm() {
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
    }

    private void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
