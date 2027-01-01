package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Integration-test connection policy. Never accepts a host or JDBC URL from
 * user configuration. Only the disposable runner's loopback port, randomly
 * named schema and non-admin credentials are accepted.
 */
public final class LocalTestDatabase {
    private LocalTestDatabase() {}

    private static final String USER = "library_test";
    private static final String PORT_ENV = "LIBRARY_TEST_DB_PORT";
    private static final String SCHEMA_ENV = "LIBRARY_TEST_DB_SCHEMA";
    private static final String PASSWORD_ENV = "LIBRARY_TEST_DB_PASSWORD";

    public static boolean requested() {
        return Boolean.getBoolean("test.mode")
                || System.getenv(PORT_ENV) != null
                || System.getenv(SCHEMA_ENV) != null
                || System.getenv(PASSWORD_ENV) != null;
    }

    /** Validate before invoking JDBC; no server connection is made here. */
    public static String validatedUrl(String port, String schema, String password) {
        if (port == null || !port.matches("[0-9]{1,5}")
                || Integer.parseInt(port) < 1024 || Integer.parseInt(port) > 65535) {
            throw new IllegalArgumentException("Expected a disposable local DB port (1024-65535)");
        }
        if (schema == null || !schema.matches("library_db_test_[0-9a-f]{16}")) {
            throw new IllegalArgumentException("Expected a fresh runner-generated test schema");
        }
        if (password == null || !password.matches("[0-9a-f]{48}")) {
            throw new IllegalArgumentException("Expected runner-generated test credentials");
        }
        return "jdbc:mysql://127.0.0.1:" + port + "/" + schema;
    }

    public static void requireConfigured() {
        if (!Boolean.getBoolean("test.mode")) {
            throw new IllegalStateException("Start tests through run_integration_tests.sh");
        }
        validatedUrl(System.getenv(PORT_ENV), System.getenv(SCHEMA_ENV), System.getenv(PASSWORD_ENV));
    }

    public static Connection connect() throws SQLException {
        requireConfigured();
        String schema = System.getenv(SCHEMA_ENV);
        String password = System.getenv(PASSWORD_ENV);
        String url = validatedUrl(System.getenv(PORT_ENV), schema, password);
        Connection connection = DriverManager.getConnection(url, USER, password);
        try {
            if (!schema.equals(connection.getCatalog())) {
                throw new SQLException("Connection did not select the disposable test schema");
            }
            return connection;
        } catch (SQLException | RuntimeException ex) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                ex.addSuppressed(closeError);
            }
            throw ex;
        }
    }
}
