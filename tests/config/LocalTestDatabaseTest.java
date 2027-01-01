package config;

import org.junit.jupiter.api.Test;
import util.LocalTestDatabase;
import util.DatabaseConnection;

import static org.junit.jupiter.api.Assertions.*;

class LocalTestDatabaseTest {
    private static final String SCHEMA = "library_db_test_0123456789abcdef";
    private static final String PASSWORD = "a".repeat(48);

    @Test
    void constructsOnlyLoopbackJdbcUrl() {
        assertEquals("jdbc:mysql://127.0.0.1:33061/" + SCHEMA,
                LocalTestDatabase.validatedUrl("33061", SCHEMA, PASSWORD));
    }

    @Test
    void rejectsHostOrJdbcUrlAsPort() {
        for (String invalid : new String[]{"192.0.2.1:3306", "localhost:3306", "3306?x=y",
                "3306,3307", "65536", "0", "1023", "3306/other", "", null}) {
            assertThrows(IllegalArgumentException.class,
                    () -> LocalTestDatabase.validatedUrl(invalid, SCHEMA, PASSWORD));
        }
    }

    @Test
    void rejectsProductionSharedOrInjectedSchema() {
        for (String invalid : new String[]{"library_db", "library_db_test", "mysql",
                SCHEMA + "?x=y", SCHEMA + "/other", "LIBRARY_DB_TEST_0123456789abcdef", "", null}) {
            assertThrows(IllegalArgumentException.class,
                    () -> LocalTestDatabase.validatedUrl("33061", invalid, PASSWORD));
        }
    }

    @Test
    void rejectsMissingOrNonGeneratedCredentials() {
        for (String invalid : new String[]{"root", "admin", "demo", "", null}) {
            assertThrows(IllegalArgumentException.class,
                    () -> LocalTestDatabase.validatedUrl("33061", SCHEMA, invalid));
        }
    }

    @Test
    void refusesToConnectWithoutRunnerConfiguration() {
        String previous = System.getProperty("test.mode");
        try {
            System.clearProperty("test.mode");
            assertThrows(IllegalStateException.class, LocalTestDatabase::connect);
        } finally {
            if (previous != null) {
                System.setProperty("test.mode", previous);
            }
        }
    }
    @Test
    void bothConnectionPathsRejectLegacyRemoteUrlWithoutRunnerEnvironment() {
        String oldMode = System.getProperty("test.mode");
        String oldUrl = System.getProperty("db.url");
        try {
            System.setProperty("test.mode", "true");
            System.setProperty("db.url", "jdbc:mysql://192.0.2.1:3306/library_db");
            assertThrows(IllegalArgumentException.class, DatabaseConnection::getConnection);
            assertThrows(IllegalArgumentException.class, DatabaseConfig::getConnection);
        } finally {
            restore("test.mode", oldMode);
            restore("db.url", oldUrl);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

}
