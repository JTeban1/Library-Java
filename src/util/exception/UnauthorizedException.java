package util.exception;

/**
 * Exception thrown when user doesn't have permission to perform an action
 */
public class UnauthorizedException extends BaseAppException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
