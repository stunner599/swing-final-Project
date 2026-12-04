package gui;

import components.AnimatedHeroPanel;
import components.CustomButton;
import components.RoundedPanel;
import database.DatabaseManager;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DashboardFrame extends JFrame {
    private static final Color NAVY = new Color(20, 31, 48);
    private static final Color NAVY_LIGHT = new Color(36, 52, 74);
    private static final Color BLUE = new Color(49, 103, 214);
    private static final Color TEAL = new Color(27, 151, 130);
    private static final Color PURPLE = new Color(126, 94, 189);
    private static final Color BACKGROUND = new Color(243, 246, 250);
    private static final Color TEXT = new Color(34, 47, 64);
    private static final Color MUTED = new Color(112, 126, 143);

    private final DatabaseManager databaseManager = new DatabaseManager();
    private final JLabel databaseStatus = new JLabel("Checking database...");
    private final JLabel productCount = metricValue();
    private final JLabel customerCount = metricValue();
    private final JLabel salesTodayCount = metricValue();
    private final Map<JLabel, Timer> countAnimations = new HashMap<JLabel, Timer>();

    public DashboardFrame() {
        setTitle("ShopDesk | Retail POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 660));
        setSize(1180, 780);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);
        setContentPane(root);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createWorkspace(), BorderLayout.CENTER);

        refreshOverview();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 22));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(226, 0));
        sidebar.setBorder(new EmptyBorder(22, 15, 16, 15));

        JPanel brand = new JPanel(new BorderLayout(11, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("S", SwingConstants.CENTER);
        mark.setOpaque(true);
        mark.setBackground(BLUE);
        mark.setForeground(Color.WHITE);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 21));
        mark.setPreferredSize(new Dimension(42, 42));
        JLabel name = new JLabel("<html><b>SHOPDESK</b><br><font size='3' color='#AAB6C5'>RETAIL POS</font></html>");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brand.add(mark, BorderLayout.WEST);
        brand.add(name, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        JLabel section = new JLabel("  MAIN MENU");
        section.setForeground(new Color(145, 160, 179));
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setBorder(new EmptyBorder(12, 0, 10, 0));
        navigation.add(section);

        addNavItem(navigation, "⌂", "Dashboard", true, event -> refreshOverview());
        addNavItem(navigation, "▦", "Products", false, event -> openProducts());
        addNavItem(navigation, "♙", "Customers", false, event -> openCustomers());
        addNavItem(navigation, "＋", "New Sale", false, event -> openSales());
        addNavItem(navigation, "▤", "Sales History", false, event -> openSalesHistory());
        sidebar.add(navigation, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        RoundedPanel userCard = new RoundedPanel(new BorderLayout(10, 0), NAVY_LIGHT, 16);
        userCard.setBorder(new EmptyBorder(12, 11, 12, 11));
        JLabel avatar = new JLabel("A", SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(72, 91, 116));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setPreferredSize(new Dimension(34, 34));
        JLabel userName = new JLabel("<html><b>Store Administrator</b><br><font color='#B7C2D0'>Local workspace</font></html>");
        userName.setForeground(Color.WHITE);
        userName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userName, BorderLayout.CENTER);
        footer.add(userCard);
        footer.add(Box.createVerticalStrut(10));
        JButton exit = new JButton("↪   Exit application");
        exit.setAlignmentX(Component.LEFT_ALIGNMENT);
        exit.setForeground(new Color(197, 208, 220));
        exit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exit.setBorder(new EmptyBorder(10, 8, 10, 8));
        exit.setContentAreaFilled(false);
        exit.setFocusPainted(false);
        exit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exit.addActionListener(event -> dispatchEvent(
                new java.awt.event.WindowEvent(this, java.awt.event.WindowEvent.WINDOW_CLOSING)));
        footer.add(exit);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavItem(JPanel navigation, String icon, String label,
                            boolean selected, ActionListener action) {
        JButton button = new JButton(icon + "    " + label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setPreferredSize(new Dimension(194, 44));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(0, 13, 0, 8));
        button.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
        button.setForeground(selected ? Color.WHITE : new Color(194, 204, 216));
        button.setBackground(selected ? NAVY_LIGHT : NAVY);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleName(label + " navigation");
        button.addActionListener(action);
        navigation.add(button);
        navigation.add(Box.createVerticalStrut(5));
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 18));
        workspace.setBackground(BACKGROUND);
        workspace.setBorder(new EmptyBorder(24, 30, 24, 30));
        workspace.add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(createWelcomeCard());
        content.add(Box.createVerticalStrut(17));
        content.add(createMetrics());
        content.add(Box.createVerticalStrut(22));

        JPanel quickHeading = new JPanel(new BorderLayout());
        quickHeading.setOpaque(false);
        JLabel quickTitle = new JLabel("Quick actions");
        quickTitle.setForeground(TEXT);
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel quickSubtitle = new JLabel("Jump into a common store task");
        quickSubtitle.setForeground(MUTED);
        quickSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(quickTitle);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(quickSubtitle);
        quickHeading.add(titleStack, BorderLayout.WEST);
        content.add(quickHeading);
        content.add(Box.createVerticalStrut(12));

        JPanel actions = new JPanel(new GridLayout(2, 2, 13, 13));
        actions.setOpaque(false);
        actions.add(actionCard("01", "Products", "Manage prices and stock levels", BLUE, "Open catalog", event -> openProducts()));
        actions.add(actionCard("02", "Customers", "Keep customer details organized", TEAL, "View customers", event -> openCustomers()));
        actions.add(actionCard("03", "New sale", "Build a basket and print a receipt", new Color(222, 133, 55), "Start checkout", event -> openSales()));
        actions.add(actionCard("04", "Sales history", "Review completed transactions", PURPLE, "View transactions", event -> openSalesHistory()));
        content.add(actions);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        workspace.add(scroll, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dashboard");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.setForeground(MUTED);
        date.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        date.setBorder(new EmptyBorder(4, 0, 0, 0));
        titleStack.add(title);
        titleStack.add(date);
        header.add(titleStack, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 3));
        right.setOpaque(false);
        databaseStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        databaseStatus.setBorder(new EmptyBorder(9, 12, 9, 12));

        JButton refresh = new JButton("⟳  Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refresh.setForeground(BLUE);
        refresh.setBackground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 231, 239)),
                new EmptyBorder(8, 11, 8, 11)));
        refresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refresh.addActionListener(event -> refreshOverview());
        right.add(refresh);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createWelcomeCard() {
        AnimatedHeroPanel hero = new AnimatedHeroPanel(new BorderLayout(18, 0));
        hero.setPreferredSize(new Dimension(0, 150));
        hero.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("YOUR STORE, AT A GLANCE");
        eyebrow.setForeground(new Color(216, 250, 244));
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel title = new JLabel("Ready for today’s business?");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel description = new JLabel("Manage inventory, customers and checkout from one simple workspace.");
        description.setForeground(new Color(231, 241, 250));
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setBorder(new EmptyBorder(6, 0, 0, 0));
        copy.add(eyebrow);
        copy.add(title);
        copy.add(description);
        hero.add(copy, BorderLayout.CENTER);

        CustomButton saleButton = new CustomButton("＋  Start a sale", new Color(238, 130, 76));
        saleButton.addActionListener(event -> openSales());
        hero.add(saleButton, BorderLayout.EAST);
        return hero;
    }

    private JPanel createMetrics() {
        JPanel metrics = new JPanel(new GridLayout(1, 3, 13, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("PRODUCTS", productCount, "Items in your catalog", BLUE));
        metrics.add(metricCard("CUSTOMERS", customerCount, "Saved customer records", TEAL));
        metrics.add(metricCard("SALES TODAY", salesTodayCount, "Completed transactions", PURPLE));
        return metrics;
    }

    private JPanel metricCard(String heading, JLabel value, String detail, Color accent) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 9), Color.WHITE, 19);
        card.setBorder(new EmptyBorder(15, 17, 15, 17));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel label = new JLabel(heading);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel dot = new JLabel("●");
        dot.setForeground(accent);
        top.add(label, BorderLayout.WEST);
        top.add(dot, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        value.setForeground(TEXT);
        card.add(value, BorderLayout.CENTER);
        JLabel note = new JLabel(detail);
        note.setForeground(MUTED);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        card.add(note, BorderLayout.SOUTH);
        return card;
    }

    private JPanel actionCard(String number, String title, String description, Color accent,
                              String buttonText, ActionListener action) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), Color.WHITE, 19);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel badge = new JLabel(number, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
        badge.setForeground(accent);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setPreferredSize(new Dimension(34, 29));
        top.add(badge, BorderLayout.WEST);
        JLabel arrow = new JLabel("↗");
        arrow.setForeground(MUTED);
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 14));
        top.add(arrow, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setForeground(TEXT);
        name.setFont(new Font("Segoe UI", Font.BOLD, 15));
        JLabel descriptionLabel = new JLabel("<html>" + description + "</html>");
        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descriptionLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
        text.add(name);
        text.add(descriptionLabel);
        card.add(text, BorderLayout.CENTER);

        JButton open = new JButton(buttonText + "  →");
        open.setHorizontalAlignment(SwingConstants.LEFT);
        open.setForeground(accent);
        open.setFont(new Font("Segoe UI", Font.BOLD, 11));
        open.setBorder(new EmptyBorder(4, 0, 0, 0));
        open.setContentAreaFilled(false);
        open.setFocusPainted(false);
        open.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        open.addActionListener(action);
        card.add(open, BorderLayout.SOUTH);
        return card;
    }

    private void animateCount(JLabel label, int target) {
        Timer previous = countAnimations.remove(label);
        if (previous != null) {
            previous.stop();
        }

        int start = 0;
        try {
            start = Integer.parseInt(label.getText());
        } catch (NumberFormatException ignored) {
            // First refresh starts from zero.
        }
        final int startValue = start;
        final int[] step = {0};
        Timer animation = new Timer(18, event -> {
            step[0]++;
            float progress = Math.min(1f, step[0] / 18f);
            int value = startValue + Math.round((target - startValue) * progress);
            label.setText(Integer.toString(value));
            if (step[0] >= 18) {
                label.setText(Integer.toString(target));
                Timer timer = (Timer) event.getSource();
                timer.stop();
                countAnimations.remove(label);
            }
        });
        countAnimations.put(label, animation);
        animation.start();
    }

    private JLabel metricValue() {
        JLabel value = new JLabel("—");
        value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        return value;
    }

    private void refreshOverview() {
        try {
            int[] counts = databaseManager.getDashboardCounts();
            animateCount(productCount, counts[0]);
            animateCount(customerCount, counts[1]);
            animateCount(salesTodayCount, counts[2]);
            databaseStatus.setText("●  DATABASE CONNECTED");
            databaseStatus.setOpaque(true);
            databaseStatus.setBackground(new Color(226, 244, 237));
            databaseStatus.setForeground(new Color(33, 126, 88));
        } catch (SQLException exception) {
            productCount.setText("—");
            customerCount.setText("—");
            salesTodayCount.setText("—");
            databaseStatus.setText("●  DATABASE OFFLINE");
            databaseStatus.setOpaque(true);
            databaseStatus.setBackground(new Color(250, 233, 230));
            databaseStatus.setForeground(new Color(167, 70, 59));
            databaseStatus.setToolTipText(exception.getMessage());
        }
        databaseStatus.setBorder(new EmptyBorder(9, 12, 9, 12));
    }

    private void openProducts() {
        JFrame window = new JFrame("ShopDesk | Products");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setMinimumSize(new Dimension(820, 590));
        window.setSize(980, 690);
        window.setLocationRelativeTo(this);
        window.setContentPane(new ProductPanel());
        window.setVisible(true);
    }

    private void openCustomers() {
        JFrame window = new JFrame("ShopDesk | Customers");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setMinimumSize(new Dimension(820, 560));
        window.setSize(940, 650);
        window.setLocationRelativeTo(this);
        window.setContentPane(new CustomerPanel());
        window.setVisible(true);
    }

    private void openSales() {
        JFrame window = new JFrame("ShopDesk | New Sale");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setMinimumSize(new Dimension(850, 600));
        window.setSize(980, 680);
        window.setLocationRelativeTo(this);
        window.setContentPane(new SalesPanel());
        window.setVisible(true);
    }

    private void openSalesHistory() {
        JFrame window = new JFrame("ShopDesk | Sales History");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setMinimumSize(new Dimension(820, 560));
        window.setSize(940, 650);
        window.setLocationRelativeTo(this);
        window.setContentPane(new SalesHistoryPanel());
        window.setVisible(true);
    }
}


