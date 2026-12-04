package gui;

import components.CustomButton;
import components.RoundedPanel;
import database.DatabaseManager;
import model.Product;
import utils.AccessibilityUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesPanel extends JPanel {
    private static final Color BLUE = new Color(43, 104, 196);
    private static final Color BACKGROUND = new Color(243, 246, 250);
    private static final Color TEXT = new Color(39, 52, 69);
    private static final Color MUTED = new Color(112, 126, 143);

    private final DatabaseManager databaseManager = new DatabaseManager();
    private final JComboBox<Product> productPicker = new JComboBox<Product>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel statusLabel = new JLabel("Loading stock...");
    private final JLabel totalLabel = new JLabel("Total: 0.00");
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"ID", "Product", "Unit price", "Quantity", "Line total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public SalesPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(26, 30, 28, 30));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("CHECKOUT");
        eyebrow.setForeground(BLUE);
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel title = new JLabel("New sale");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setBorder(new EmptyBorder(6, 0, 0, 0));
        JLabel subtitle = new JLabel("Add items to the basket, then complete the sale to update stock.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));
        header.add(eyebrow);
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(createAddItemCard(), BorderLayout.NORTH);
        content.add(createCartCard(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
        refreshProducts();
    }

    private JPanel createAddItemCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 6));
        fields.setOpaque(false);
        JLabel label = new JLabel("SELECT PRODUCT");
        label.setForeground(MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        productPicker.setFont(new Font("SansSerif", Font.PLAIN, 13));
        AccessibilityUtil.describe(productPicker, "Product to add to sale", "Choose a product that has stock available.");
        fields.add(label);
        fields.add(productPicker);
        card.add(fields, BorderLayout.CENTER);

        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        action.setOpaque(false);
        quantitySpinner.setPreferredSize(new Dimension(78, 38));
        AccessibilityUtil.describe(quantitySpinner, "Sale quantity", "Choose how many units to add to the basket.");
        action.add(quantitySpinner);
        CustomButton add = new CustomButton("Add to basket");
        add.addActionListener(event -> addToBasket());
        action.add(add);
        card.add(action, BorderLayout.EAST);
        return card;
    }

    private JPanel createCartCard() {
        JPanel card = whiteCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Sale basket");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        heading.add(title, BorderLayout.WEST);
        heading.add(statusLabel, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

        JTable cart = new JTable(cartModel);
        cart.setRowHeight(34);
        cart.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cart.setForeground(TEXT);
        cart.setGridColor(new Color(234, 238, 243));
        cart.setShowVerticalLines(false);
        cart.setFillsViewportHeight(true);
        cart.getColumnModel().getColumn(0).setMinWidth(0);
        cart.getColumnModel().getColumn(0).setMaxWidth(0);
        cart.getColumnModel().getColumn(0).setPreferredWidth(0);
        cart.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        cart.getTableHeader().setForeground(MUTED);
        cart.getTableHeader().setBackground(new Color(248, 250, 252));
        cart.getTableHeader().setPreferredSize(new Dimension(0, 36));
        AccessibilityUtil.describe(cart, "Current sale basket", "Products and quantities in the current sale.");
        card.add(new JScrollPane(cart), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        totalLabel.setForeground(TEXT);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        footer.add(totalLabel, BorderLayout.WEST);
        CustomButton complete = new CustomButton("Complete sale");
        complete.addActionListener(event -> completeSale());
        footer.add(complete, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void refreshProducts() {
        productPicker.removeAllItems();
        try {
            List<Product> products = databaseManager.getAllProducts();
            for (Product product : products) {
                if (product.getStockQuantity() > 0) {
                    productPicker.addItem(product);
                }
            }
            statusLabel.setText(productPicker.getItemCount() + " products available");
            if (productPicker.getItemCount() == 0) {
                statusLabel.setText("No products in stock");
            }
        } catch (SQLException exception) {
            statusLabel.setForeground(new Color(173, 73, 58));
            statusLabel.setText("Database unavailable");
            statusLabel.setToolTipText("Start MariaDB and check the database setup and JDBC driver.");
        }
    }

    private void addToBasket() {
        Product selected = (Product) productPicker.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Add products and stock before starting a sale.",
                    "No products available", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();
        for (int row = 0; row < cartModel.getRowCount(); row++) {
            if ((Integer) cartModel.getValueAt(row, 0) == selected.getProductId()) {
                int existing = (Integer) cartModel.getValueAt(row, 3);
                int updated = existing + quantity;
                if (updated > selected.getStockQuantity()) {
                    showStockWarning(selected);
                    return;
                }
                cartModel.setValueAt(updated, row, 3);
                updateLineTotal(row, selected.getPrice(), updated);
                updateTotal();
                return;
            }
        }

        if (quantity > selected.getStockQuantity()) {
            showStockWarning(selected);
            return;
        }
        cartModel.addRow(new Object[]{selected.getProductId(), selected.getProductName(),
                selected.getPrice(), quantity, selected.getPrice() * quantity});
        updateTotal();
    }

    private void completeSale() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add at least one product to the basket.",
                    "Basket is empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Map<Integer, Integer> quantities = new LinkedHashMap<Integer, Integer>();
        StringBuilder receipt = new StringBuilder();
        receipt.append("RETAIL POS RECEIPT\n");
        receipt.append("--------------------------------\n");
        for (int row = 0; row < cartModel.getRowCount(); row++) {
            int id = (Integer) cartModel.getValueAt(row, 0);
            String name = (String) cartModel.getValueAt(row, 1);
            int quantity = (Integer) cartModel.getValueAt(row, 3);
            double lineTotal = ((Number) cartModel.getValueAt(row, 4)).doubleValue();
            quantities.put(id, quantity);
            receipt.append(name).append("  x").append(quantity).append("  ")
                    .append(formatMoney(lineTotal)).append('\n');
        }

        try {
            int receiptNumber = databaseManager.recordSale(quantities);
            receipt.append("--------------------------------\n");
            receipt.append("TOTAL: ").append(totalLabel.getText().replace("Total: ", "")).append('\n');
            receipt.append("Receipt #: ").append(receiptNumber).append('\n');
            receipt.append("Thank you for shopping with us!");
            JTextArea receiptArea = new JTextArea(receipt.toString(), 14, 36);
            receiptArea.setEditable(false);
            receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(receiptArea),
                    "Sale complete", JOptionPane.INFORMATION_MESSAGE);
            cartModel.setRowCount(0);
            updateTotal();
            refreshProducts();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this,
                    "The sale was not completed and stock was not changed.\n\nDetails: " + exception.getMessage(),
                    "Unable to complete sale", JOptionPane.ERROR_MESSAGE);
            refreshProducts();
        }
    }

    private void updateLineTotal(int row, double price, int quantity) {
        cartModel.setValueAt(price * quantity, row, 4);
    }

    private void updateTotal() {
        double total = 0;
        for (int row = 0; row < cartModel.getRowCount(); row++) {
            total += ((Number) cartModel.getValueAt(row, 4)).doubleValue();
        }
        totalLabel.setText("Total: " + formatMoney(total));
    }

    private String formatMoney(double value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }

    private void showStockWarning(Product product) {
        JOptionPane.showMessageDialog(this,
                "Only " + product.getStockQuantity() + " units of " + product.getProductName() + " are in stock.",
                "Insufficient stock", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel whiteCard() {
        return new RoundedPanel(new BorderLayout(), Color.WHITE, 18);
    }
}
