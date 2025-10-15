package util;

import model.User;

/**
 * Singleton class to manage user session
 * Stores the currently authenticated user
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {
        // Private constructor for singleton
    }
    
    /**
     * Get the singleton instance
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    /**
     * Login a user
     */
    public void login(User user) {
        this.currentUser = user;
    }
    
    /**
     * Logout the current user
     */
    public void logout() {
        this.currentUser = null;
    }
    
    /**
     * Get the currently logged in user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if a user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }
    
    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return isAuthenticated() && currentUser.isAdmin();
    }
    
    /**
     * Check if current user is assistant
     */
    public boolean isAssistant() {
        return isAuthenticated() && currentUser.isAssistant();
    }
}
