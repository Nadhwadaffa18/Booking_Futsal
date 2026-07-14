package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/db_futsal_cinema";
    private static final String USER = "root";
    private static final String PASS = ""; // Kosongkan jika menggunakan XAMPP bawaan

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}