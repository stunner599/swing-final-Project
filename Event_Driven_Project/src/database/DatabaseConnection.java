package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens connections to the POS MySQL database. */
public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mariadb://localhost:3306/retail_pos_db?sslMode=disable";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                setting("POS_DB_URL", DEFAULT_URL),
                setting("POS_DB_USER", "root"),
                setting("POS_DB_PASSWORD", ""));
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
