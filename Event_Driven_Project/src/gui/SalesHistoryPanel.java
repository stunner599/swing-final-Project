package gui;

import components.CustomButton;
import components.RoundedPanel;
import database.DatabaseManager;
import model.Sale;
import utils.AccessibilityUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class SalesHistoryPanel extends JPanel {
    private static final Color BACKGROUND = new Color(244, 247, 251);
    private static final Color TEXT = new Color(39, 52, 69);
    private static final Color MUTED = new Color(112, 126, 143);

    private final DatabaseManager databaseManager = new DatabaseManager();
    private final JLabel status = new JLabel("Loading sales...");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Receipt number", "Date and time", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public SalesHistoryPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(26, 30, 28, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("TRANSACTIONS");
        eyebrow.setForeground(new Color(43, 104, 196));
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JLabel title = new JLabel("Sales history");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setBorder(new EmptyBorder(6, 0, 0, 0));
        JLabel subtitle = new JLabel("Review completed transactions and receipt totals.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));
        titles.add(eyebrow);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        CustomButton refresh = new CustomButton("Refresh");
        refresh.addActionListener(event -> loadSales());
        header.add(refresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), Color.WHITE, 18);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        status.setForeground(MUTED);
        status.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel tableTitle = new JLabel("Completed sales");
        tableTitle.setForeground(TEXT);
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel cardHeading = new JPanel(new BorderLayout());
        cardHeading.setOpaque(false);
        cardHeading.add(tableTitle, BorderLayout.WEST);
        cardHeading.add(status, BorderLayout.EAST);
        card.add(cardHeading, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(new Color(234, 238, 243));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        AccessibilityUtil.describe(table, "Sales history", "Completed sale receipts with date and total amount.");
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadSales();
    }

    private void loadSales() {
        try {
            List<Sale> sales = databaseManager.getSalesHistory();
            model.setRowCount(0);
            NumberFormat money = NumberFormat.getNumberInstance(Locale.US);
            money.setMinimumFractionDigits(2);
            money.setMaximumFractionDigits(2);
            for (Sale sale : sales) {
                model.addRow(new Object[]{sale.getSaleId(), sale.getSaleDate(),
                        money.format(sale.getTotalAmount())});
            }
            status.setForeground(MUTED);
            status.setText(sales.size() + " completed sales");
        } catch (SQLException exception) {
            model.setRowCount(0);
            status.setForeground(new Color(173, 73, 58));
            status.setText("Database unavailable");
            status.setToolTipText("Start MySQL and check the database setup and JDBC driver.");
        }
    }
}
