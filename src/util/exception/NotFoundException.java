package util.exception;

/**
 * Exception thrown when a requested resource cannot be found
 * Use for: book not found, member not found, loan not found, user not found
 */
public class NotFoundException extends BaseAppException {
    
    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
