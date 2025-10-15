package util.validation;

import model.User;
import util.exception.BadRequestException;

/**
 * Validator for User entity
 */
public class UserValidator {

    private static final int MIN_PASSWORD_LENGTH = 4;

    /**
     * Validates user data
     * @param user The user to validate
     * @throws BadRequestException if validation fails
     */
    public static void validate(User user) {
        CommonValidator.validateNotNull(user, "User data");
        CommonValidator.validateRequired(user.getUsername(), "Username");
        CommonValidator.validateRequired(user.getPassword(), "Password");
        CommonValidator.validateRequired(user.getEmail(), "Email");
        
        // Email format validation
        CommonValidator.validateEmailFormat(user.getEmail());
        
        // Password length validation
        CommonValidator.validateMinLength(user.getPassword(), MIN_PASSWORD_LENGTH, "Password");
    }
}
