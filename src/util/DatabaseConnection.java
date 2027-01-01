package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple database connection manager
 * Handles MySQL connection using JDBC
 */
public class DatabaseConnection {
    
    private static String DB_URL;
    private static String DB_USER;
    private static String DB_PASSWORD;
    
    // Load configuration when class is loaded
    static {
        loadConfiguration();
    }
    
    /**
     * Load database configuration from properties file
     */
    private static void loadConfiguration() {
        // Never read application credentials in a test process.
        if (LocalTestDatabase.requested()) {
            return;
        }

        Properties props = new Properties();
        try {
            // Try to load from classpath
            InputStream input = DatabaseConnection.class.getClassLoader()
                    .getResourceAsStream("config/database.properties");
            
            if (input == null) {
                throw new IOException("Unable to find config/database.properties in classpath");
            }
            
            props.load(input);
            
            DB_URL = props.getProperty("db.url");
            DB_USER = props.getProperty("db.username");
            DB_PASSWORD = props.getProperty("db.password");
            
            // Load MySQL JDBC driver
            Class.forName(props.getProperty("db.driver"));
            
            System.out.println("✓ Database configuration loaded");
            
            input.close();
            
        } catch (IOException e) {
            System.err.println("⚠ Error loading database.properties: " + e.getMessage());
            System.err.println("  Make sure config/database.properties exists in classpath");
        } catch (ClassNotFoundException e) {
            System.err.println("⚠ MySQL JDBC Driver not found: " + e.getMessage());
            System.err.println("  Make sure mysql-connector-j jar is in lib/ folder");
        }
    }
    
    /**
     * Get a new database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (LocalTestDatabase.requested()) {
            return LocalTestDatabase.connect();
        }
        if (DB_URL == null) {
            throw new SQLException("Application database configuration is missing");
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
    
    /**
     * Test database connection
     * 
     * @return true if connection is successful
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("⚠ Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Close a connection safely
     * 
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("⚠ Error closing connection: " + e.getMessage());
            }
        }
    }
}
