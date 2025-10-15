package util.exception;

/**
 * Exception thrown when input data is invalid or fails validation
 * Use for: missing required fields, invalid formats, invalid values
 */
public class BadRequestException extends BaseAppException {
    
    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
