package controller;

import java.util.List;

import model.User;
import service.UserService;
import util.exception.BaseAppException;
import util.validation.AuthorizationValidator;

/**
 * Controller for user operations
 * Handles authentication and user management
 */
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get a user by ID (Admin only)
     * @return User or null if error occurs
     * @throws BaseAppException if authorization fails
     */
    public User getUser(String userId) throws BaseAppException {
        AuthorizationValidator.requireAdmin();
        Integer id = Integer.parseInt(userId);
        return userService.getUser(id);
    }

    /**
     * List all users (Admin only)
     * @return List of users
     * @throws BaseAppException if authorization fails
     */
    public List<User> listAllUsers() throws BaseAppException {
        AuthorizationValidator.requireAdmin();
        return userService.listAllUsers();
    }

    /**
     * Create a new user (Admin only)
     * @throws BaseAppException if operation fails or authorization fails
     */
    public void createUser(User user) throws BaseAppException {
        AuthorizationValidator.requireAdmin();
        userService.createUser(user);
    }

    /**
     * Update a user (Admin only)
     * @throws BaseAppException if operation fails or authorization fails
     */
    public void updateUser(User user) throws BaseAppException {
        AuthorizationValidator.requireAdmin();
        userService.updateUser(user);
    }

    /**
     * Delete a user (Admin only)
     * @throws BaseAppException if operation fails or authorization fails
     */
    public void deleteUser(String userId) throws BaseAppException {
        AuthorizationValidator.requireAdmin();
        Integer id = Integer.parseInt(userId);
        userService.deleteUser(id);
    }
}
