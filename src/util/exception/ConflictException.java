package util.exception;

/**
 * Exception thrown when a business rule is violated or a conflict is detected
 * Use for: duplicate resources, book not available, member not active, 
 *          book already loaned, overlapping reservations
 */
public class ConflictException extends BaseAppException {
    
    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
