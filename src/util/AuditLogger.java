package util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import model.User;

/**
 * Audit Logger for tracking all user operations and actions
 * All operations are logged to a single file: logs/audit.log
 */
public class AuditLogger {

    private static final String LOG_FILE = "logs/audit.log";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Log an operation performed by a user
     * 
     * @param action  The action/operation performed (e.g., "LOGIN", "CREATE_BOOK",
     *                "DELETE_USER")
     * @param details Additional details about the operation
     */
    public static void log(String action, String details) {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        String username = currentUser != null ? currentUser.getUsername() : "SYSTEM";
        String userRole = currentUser != null ? currentUser.getRole().name() : "SYSTEM";

        log(username, userRole, action, details);
    }

    /**
     * Log an operation with explicit user information
     * 
     * @param username The username performing the action
     * @param userRole The role of the user
     * @param action   The action/operation performed
     * @param details  Additional details about the operation
     */
    public static void log(String username, String userRole, String action, String details) {
        try {
            // Create logs directory if it doesn't exist
            java.io.File logsDir = new java.io.File("logs");
            if (!logsDir.exists()) {
                logsDir.mkdirs();
            }

            // Prepare log entry
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String logEntry = String.format("[%s] [%s] [%s] %s - %s%n",
                    timestamp, username, userRole, action, details);

            // Append to log file
            try (FileWriter fw = new FileWriter(LOG_FILE, true);
                    BufferedWriter bw = new BufferedWriter(fw);
                    PrintWriter out = new PrintWriter(bw)) {
                out.print(logEntry);
            }

        } catch (IOException e) {
            // Don't throw exception for logging failures - just print to console
            System.err.println("Failed to write to audit log: " + e.getMessage());
        }
    }

    /**
     * Log authentication attempts
     * 
     * @param username The username attempting to login
     * @param success  Whether the login was successful
     */
    public static void logAuthentication(String username, boolean success) {
        String action = success ? "LOGIN_SUCCESS" : "LOGIN_FAILED";
        String details = success ? "User logged in successfully" : "Failed login attempt";
        log(username, "UNKNOWN", action, details);
    }

    /**
     * Log user logout
     */
    public static void logLogout() {
        log("LOGOUT", "User logged out");
    }

    /**
     * Log book operations
     */
    public static void logBookOperation(String operation, String bookDetails) {
        log("BOOK_" + operation, bookDetails);
    }

    /**
     * Log loan operations
     */
    public static void logLoanOperation(String operation, String loanDetails) {
        log("LOAN_" + operation, loanDetails);
    }

    /**
     * Log user management operations
     */
    public static void logUserOperation(String operation, String userDetails) {
        log("USER_" + operation, userDetails);
    }

    /**
     * Log report generation
     */
    public static void logReportGeneration(String reportType) {
        log("REPORT_GENERATED", "Report type: " + reportType);
    }

    /**
     * Log search operations
     */
    public static void logSearch(String searchType, String searchTerm) {
        log("SEARCH_" + searchType, "Search term: " + searchTerm);
    }

    /**
     * Log system errors
     */
    public static void logError(String operation, String errorMessage) {
        log("ERROR_" + operation, errorMessage);
    }
}
