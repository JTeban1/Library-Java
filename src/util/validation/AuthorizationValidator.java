package util.validation;

import model.User;
import util.SessionManager;
import util.exception.UnauthorizedException;

/**
 * Validator for authorization and access control
 */
public class AuthorizationValidator {
    
    /**
     * Require that a user is authenticated
     * @throws UnauthorizedException if not authenticated
     */
    public static void requireAuthenticated() throws UnauthorizedException {
        SessionManager sessionManager = SessionManager.getInstance();
        if (!sessionManager.isAuthenticated()) {
            throw new UnauthorizedException("You must be logged in to perform this action");
        }
    }
    
    /**
     * Require that the current user is an admin
     * @throws UnauthorizedException if not admin
     */
    public static void requireAdmin() throws UnauthorizedException {
        requireAuthenticated();
        SessionManager sessionManager = SessionManager.getInstance();
        if (!sessionManager.isAdmin()) {
            throw new UnauthorizedException("This action requires administrator privileges");
        }
    }
    
    /**
     * Require that the current user is an admin or assistant
     * @throws UnauthorizedException if not admin or assistant
     */
    public static void requireAdminOrAssistant() throws UnauthorizedException {
        requireAuthenticated();
        SessionManager sessionManager = SessionManager.getInstance();
        User currentUser = sessionManager.getCurrentUser();
        
        if (!currentUser.isAdmin() && !currentUser.isAssistant()) {
            throw new UnauthorizedException("This action requires administrator or assistant privileges");
        }
    }
    
    /**
     * Check if current user has admin privileges
     */
    public static boolean hasAdminPrivileges() {
        SessionManager sessionManager = SessionManager.getInstance();
        return sessionManager.isAuthenticated() && sessionManager.isAdmin();
    }
    
    /**
     * Check if current user has assistant privileges
     */
    public static boolean hasAssistantPrivileges() {
        SessionManager sessionManager = SessionManager.getInstance();
        return sessionManager.isAuthenticated() && sessionManager.isAssistant();
    }
}
