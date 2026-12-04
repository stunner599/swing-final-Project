package database;

import model.Product;
import model.Customer;
import model.Sale;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Database operations for products and completed sales. */
public class DatabaseManager {
    public int[] getDashboardCounts() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM products), "
                + "(SELECT COUNT(*) FROM customers), "
                + "(SELECT COUNT(*) FROM sales WHERE DATE(sale_date) = CURRENT_DATE)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                return new int[]{results.getInt(1), results.getInt(2), results.getInt(3)};
            }
        }
        return new int[]{0, 0, 0};
    }

    public void addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (product_name, category, price, stock_quantity) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getProductName());
            statement.setString(2, product.getCategory());
            statement.setDouble(3, product.getPrice());
            statement.setInt(4, product.getStockQuantity());
            statement.executeUpdate();
        }
    }

    public List<Product> getAllProducts() throws SQLException {
        String sql = "SELECT product_id, product_name, category, price, stock_quantity FROM products ORDER BY product_name";
        List<Product> products = new ArrayList<Product>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                products.add(readProduct(results));
            }
        }
        return products;
    }

    public int recordSale(Map<Integer, Integer> quantities) throws SQLException {
        if (quantities == null || quantities.isEmpty()) {
            throw new SQLException("A sale must contain at least one product.");
        }

        String productSql = "SELECT product_name, price, stock_quantity FROM products WHERE product_id = ? FOR UPDATE";
        String saleSql = "INSERT INTO sales (total_amount) VALUES (?)";
        String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        String stockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                List<SaleLine> lines = new ArrayList<SaleLine>();

                for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
                    int productId = entry.getKey();
                    int quantity = entry.getValue();
                    if (quantity <= 0) {
                        throw new SQLException("Sale quantities must be positive.");
                    }
                    try (PreparedStatement statement = connection.prepareStatement(productSql)) {
                        statement.setInt(1, productId);
                        try (ResultSet result = statement.executeQuery()) {
                            if (!result.next()) {
                                throw new SQLException("A selected product no longer exists.");
                            }
                            int stock = result.getInt("stock_quantity");
                            if (stock < quantity) {
                                throw new SQLException("Not enough stock for " + result.getString("product_name") + ".");
                            }
                            BigDecimal price = result.getBigDecimal("price");
                            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(quantity));
                            total = total.add(lineTotal);
                            lines.add(new SaleLine(productId, quantity, price, lineTotal));
                        }
                    }
                }

                int saleId;
                try (PreparedStatement statement = connection.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setBigDecimal(1, total);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("MySQL did not return a receipt number.");
                        }
                        saleId = keys.getInt(1);
                    }
                }

                for (SaleLine line : lines) {
                    try (PreparedStatement statement = connection.prepareStatement(itemSql)) {
                        statement.setInt(1, saleId);
                        statement.setInt(2, line.productId);
                        statement.setInt(3, line.quantity);
                        statement.setBigDecimal(4, line.unitPrice);
                        statement.setBigDecimal(5, line.lineTotal);
                        statement.executeUpdate();
                    }
                    try (PreparedStatement statement = connection.prepareStatement(stockSql)) {
                        statement.setInt(1, line.quantity);
                        statement.setInt(2, line.productId);
                        statement.setInt(3, line.quantity);
                        if (statement.executeUpdate() != 1) {
                            throw new SQLException("Stock changed while completing the sale. Please try again.");
                        }
                    }
                }
                connection.commit();
                return saleId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void addCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (full_name, phone, email) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.executeUpdate();
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {
        String createSql = "CREATE TABLE IF NOT EXISTS customers ("
                + "customer_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "full_name VARCHAR(120) NOT NULL, "
                + "phone VARCHAR(40) NOT NULL, "
                + "email VARCHAR(160) NOT NULL DEFAULT '', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String sql = "SELECT customer_id, full_name, phone, email FROM customers ORDER BY full_name";
        List<Customer> customers = new ArrayList<Customer>();
        try (Connection connection = DatabaseConnection.getConnection()) {
            try (Statement createTable = connection.createStatement()) {
                createTable.executeUpdate(createSql);
            }
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    customers.add(new Customer(results.getInt("customer_id"),
                            results.getString("full_name"),
                            results.getString("phone"),
                            results.getString("email")));
                }
            }
        }
        return customers;
    }

    public List<Sale> getSalesHistory() throws SQLException {
        String sql = "SELECT sale_id, total_amount, sale_date FROM sales ORDER BY sale_date DESC";
        List<Sale> sales = new ArrayList<Sale>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                sales.add(new Sale(results.getInt("sale_id"),
                        results.getBigDecimal("total_amount"),
                        results.getTimestamp("sale_date")));
            }
        }
        return sales;
    }

    private Product readProduct(ResultSet results) throws SQLException {
        return new Product(
                results.getInt("product_id"),
                results.getString("product_name"),
                results.getString("category"),
                results.getDouble("price"),
                results.getInt("stock_quantity"));
    }

    private static final class SaleLine {
        private final int productId;
        private final int quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal lineTotal;

        private SaleLine(int productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.lineTotal = lineTotal;
        }
    }
}
