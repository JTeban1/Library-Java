package util.exception;

/**
 * Exception thrown when a service operation fails due to technical errors
 * Use for: database errors, unexpected errors, system failures
 * Usually wraps DataAccessException or other technical exceptions
 */
public class ServiceException extends BaseAppException {
    
    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
