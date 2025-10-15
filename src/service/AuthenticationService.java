package service;

import dao.UserDao;
import model.User;
import util.AuditLogger;
import util.SessionManager;
import util.exception.AuthenticationException;
import util.exception.ServiceException;

/**
 * Service for user authentication
 */
public class AuthenticationService {
    private final UserDao userDao;
    private final SessionManager sessionManager;
    
    public AuthenticationService(UserDao userDao) {
        this.userDao = userDao;
        this.sessionManager = SessionManager.getInstance();
    }
    
    /**
     * Authenticate a user with username and password
     * @param username The username
     * @param password The password
     * @return The authenticated user
     * @throws AuthenticationException if authentication fails
     * @throws ServiceException if a service error occurs
     */
    public User login(String username, String password) throws AuthenticationException, ServiceException {
        try {
            // Validate inputs
            if (username == null || username.trim().isEmpty()) {
                throw new AuthenticationException("Username is required");
            }
            
            if (password == null || password.trim().isEmpty()) {
                throw new AuthenticationException("Password is required");
            }
            
            // Find user by username
            User user = userDao.findByUsername(username.trim());
            
            if (user == null) {
                throw new AuthenticationException("Invalid username or password");
            }
            
            // Verify password
            if (!user.getPassword().equals(password)) {
                AuditLogger.logAuthentication(username, false);
                throw new AuthenticationException("Invalid username or password");
            }
            
            // Login successful - store in session
            sessionManager.login(user);
            AuditLogger.logAuthentication(username, true);
            
            return user;
            
        } catch (AuthenticationException e) {
            throw e;
        } catch (Exception e) {
            AuditLogger.logError("LOGIN", e.getMessage());
            throw new ServiceException("Error during authentication: " + e.getMessage(), e);
        }
    }
    
    /**
     * Logout the current user
     */
    public void logout() {
        AuditLogger.logLogout();
        sessionManager.logout();
    }
    
    /**
     * Get the currently logged in user
     */
    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }
    
    /**
     * Check if a user is authenticated
     */
    public boolean isAuthenticated() {
        return sessionManager.isAuthenticated();
    }
}
