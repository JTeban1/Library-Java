package config;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import util.LocalTestDatabase;

public class DatabaseConfig {
    private static Properties properties = new Properties();
    
    static {
        try {
            if (!LocalTestDatabase.requested()) {
                // Try to load from classpath first
                InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config/database.properties");
            
                // If not found in classpath, try loading from file system
                if (input == null) {
                    String userDir = System.getProperty("user.dir");
                    String propertiesPath = userDir + "/src/config/database.properties";
                    input = new FileInputStream(propertiesPath);
                    System.out.println("Loading properties from: " + propertiesPath);
                }
            
                properties.load(input);
                input.close();
                System.out.println("Database properties loaded successfully.");
            }
            
        } catch (Exception ex) {
            System.out.println("Error loading database.properties: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        if (LocalTestDatabase.requested()) {
            return LocalTestDatabase.connect();
        }
        String host = properties.getProperty("db.host");
        String port = properties.getProperty("db.port");
        String database = properties.getProperty("db.database");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        
        String url = String.format("jdbc:mysql://%s:%s/%s", host, port, database);
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Add it to your library path.");
            e.printStackTrace();
        }
        
        return DriverManager.getConnection(url, username, password);
    }
    
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed successfully.");
            } catch (SQLException e) {
                System.out.println("Error closing database connection.");
                e.printStackTrace();
            }
        }
    }
}
