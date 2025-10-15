package util.validation;

import util.exception.BadRequestException;

/**
 * Common validation utilities for shared validation logic
 */
public class CommonValidator {

    /**
     * Validates that a string is not null or empty
     * @param value The string to validate
     * @param fieldName The field name for error messages
     * @throws BadRequestException if validation fails
     */
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(fieldName + " is required");
        }
    }

    /**
     * Validates that an object is not null
     * @param object The object to validate
     * @param objectName The object name for error messages
     * @throws BadRequestException if validation fails
     */
    public static void validateNotNull(Object object, String objectName) {
        if (object == null) {
            throw new BadRequestException(objectName + " cannot be null");
        }
    }

    /**
     * Validates email format
     * @param email The email to validate
     * @throws BadRequestException if email format is invalid
     */
    public static void validateEmailFormat(String email) {
        if (email == null || !email.contains("@")) {
            throw new BadRequestException("Invalid email format");
        }
    }

    /**
     * Validates minimum length for a string
     * @param value The string to validate
     * @param minLength The minimum length required
     * @param fieldName The field name for error messages
     * @throws BadRequestException if validation fails
     */
    public static void validateMinLength(String value, int minLength, String fieldName) {
        if (value == null || value.length() < minLength) {
            throw new BadRequestException(fieldName + " must be at least " + minLength + " characters");
        }
    }
}
