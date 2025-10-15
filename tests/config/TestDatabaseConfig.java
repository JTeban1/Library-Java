package config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Test database configuration and utilities
 * Uses library_db_test database for integration tests
 * Configuration loaded from tests/config/test-database.properties
 */
public class TestDatabaseConfig {
    
    private static String TEST_DB_URL;
    private static String TEST_DB_USER;
    private static String TEST_DB_PASSWORD;
    private static String MYSQL_URL;
    
    // Load configuration when class is loaded
    static {
        loadConfiguration();
    }
    
    /**
     * Load test database configuration from properties file
     */
    private static void loadConfiguration() {
        Properties props = new Properties();
        
        try {
            // Try to load from classpath
            InputStream input = TestDatabaseConfig.class.getClassLoader()
                    .getResourceAsStream("config/test-database.properties");
            
            if (input == null) {
                throw new IOException("Unable to find config/test-database.properties in classpath");
            }
            
            props.load(input);
            
            TEST_DB_URL = props.getProperty("test.db.url");
            TEST_DB_USER = props.getProperty("test.db.username");
            TEST_DB_PASSWORD = props.getProperty("test.db.password");
            MYSQL_URL = props.getProperty("mysql.url");
            
            // Load MySQL JDBC driver
            Class.forName(props.getProperty("test.db.driver"));
            
            System.out.println("✓ Test database configuration loaded from properties file");
            
            input.close();
            
        } catch (IOException e) {
            System.err.println("⚠ Error loading test-database.properties: " + e.getMessage());
            System.err.println("  Make sure config/test-database.properties exists in classpath");
            throw new RuntimeException("Cannot load test database configuration", e);
        } catch (ClassNotFoundException e) {
            System.err.println("⚠ MySQL JDBC Driver not found: " + e.getMessage());
            throw new RuntimeException("Cannot load JDBC driver", e);
        }
    }
    
    /**
     * Creates the test database if it doesn't exist
     */
    public static void createTestDatabase() {
        try (Connection conn = DriverManager.getConnection(MYSQL_URL, TEST_DB_USER, TEST_DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            // Create test database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS library_db_test");
            System.out.println("✓ Test database 'library_db_test' created/verified");
            
        } catch (SQLException e) {
            System.err.println("Failed to create test database: " + e.getMessage());
            throw new RuntimeException("Cannot create test database", e);
        }
    }
    
    /**
     * Sets up the test database schema
     */
    public static void setupSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Drop existing tables
            stmt.executeUpdate("DROP TABLE IF EXISTS loans");
            stmt.executeUpdate("DROP TABLE IF EXISTS books");
            stmt.executeUpdate("DROP TABLE IF EXISTS users");
            
            // Create users table
            stmt.executeUpdate(
                "CREATE TABLE users (" +
                "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "full_name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "role ENUM('ADMIN', 'ASSISTANT', 'MEMBER') NOT NULL, " +
                "status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // Create books table (matching schema.sql exactly)
            stmt.executeUpdate(
                "CREATE TABLE books (" +
                "book_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "author VARCHAR(255) NOT NULL, " +
                "isbn VARCHAR(20) UNIQUE, " +
                "publisher VARCHAR(255), " +
                "year_published INT, " +
                "genre VARCHAR(100), " +
                "quantity INT DEFAULT 1, " +
                "availability_status ENUM('AVAILABLE', 'LOANED', 'RESERVED', 'MAINTENANCE') DEFAULT 'AVAILABLE'" +
                ")"
            );
            
            // Create loans table
            stmt.executeUpdate(
                "CREATE TABLE loans (" +
                "loan_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "book_id INT NOT NULL, " +
                "user_id INT NOT NULL, " +
                "loan_date DATE NOT NULL, " +
                "due_date DATE NOT NULL, " +
                "return_date DATE, " +
                "status ENUM('ACTIVE', 'RETURNED', 'OVERDUE') DEFAULT 'ACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (book_id) REFERENCES books(book_id), " +
                "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                "INDEX idx_loans_status (status), " +
                "INDEX idx_loans_due_date (due_date)" +
                ")"
            );
            
            System.out.println("✓ Test database schema created");
            
        } catch (SQLException e) {
            System.err.println("Failed to setup schema: " + e.getMessage());
            throw new RuntimeException("Cannot setup test schema", e);
        }
    }
    
    /**
     * Cleans all data from test database tables
     */
    public static void cleanDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
            stmt.executeUpdate("TRUNCATE TABLE loans");
            stmt.executeUpdate("TRUNCATE TABLE books");
            stmt.executeUpdate("TRUNCATE TABLE users");
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
            
            System.out.println("✓ Test database cleaned");
            
        } catch (SQLException e) {
            System.err.println("Failed to clean database: " + e.getMessage());
            throw new RuntimeException("Cannot clean test database", e);
        }
    }
    
    /**
     * Gets a connection to the test database
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(TEST_DB_URL, TEST_DB_USER, TEST_DB_PASSWORD);
    }
    
    /**
     * Configures the system to use test database
     */
    public static void useTestDatabase() {
        System.setProperty("db.url", TEST_DB_URL);
        System.setProperty("db.username", TEST_DB_USER);
        System.setProperty("db.password", TEST_DB_PASSWORD);
        System.setProperty("test.mode", "true");
    }
    
    /**
     * Drops the test database (cleanup)
     */
    public static void dropTestDatabase() {
        try (Connection conn = DriverManager.getConnection(MYSQL_URL, TEST_DB_USER, TEST_DB_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("DROP DATABASE IF EXISTS library_db_test");
            System.out.println("✓ Test database dropped");
            
        } catch (SQLException e) {
            System.err.println("Failed to drop test database: " + e.getMessage());
        }
    }
}
