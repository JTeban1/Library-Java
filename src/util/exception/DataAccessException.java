package util.exception;

/**
 * Checked exception for data access errors
 * Forces explicit handling in repository operations
 * Used for: file I/O errors, database connection/query errors
 */
public class DataAccessException extends Exception {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
