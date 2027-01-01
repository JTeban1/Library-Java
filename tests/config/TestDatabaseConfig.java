package config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import util.LocalTestDatabase;

/** Schema and fixtures for a disposable local integration-test database. */
public class TestDatabaseConfig {
    /**
     * Sets up the test database schema
     */
    public static void setupSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Fail if tables already exist: never reset an existing schema.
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
            
            // Respect foreign keys and retain the schema.
            stmt.executeUpdate("DELETE FROM loans");
            stmt.executeUpdate("DELETE FROM books");
            stmt.executeUpdate("DELETE FROM users");
            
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
        return LocalTestDatabase.connect();
    }
    
    /**
     * Verifies the runner supplied disposable local test configuration
     */
    public static void useTestDatabase() {
        LocalTestDatabase.requireConfigured();
    }
}
