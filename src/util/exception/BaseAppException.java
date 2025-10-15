package util.exception;

/**
 * Abstract base class for all application exceptions
 * Provides common functionality for all custom exceptions in the library system
 */
public abstract class BaseAppException extends RuntimeException {
    
    public BaseAppException(String message) {
        super(message);
    }

    public BaseAppException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Get a detailed message including the cause
     */
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append(getMessage());
        if (getCause() != null) {
            sb.append(" | Cause: ").append(getCause().getMessage());
        }
        return sb.toString();
    }
    
    /**
     * Get the exception type name for logging/display
     */
    public String getExceptionType() {
        return this.getClass().getSimpleName();
    }
}
