package ui;

import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import model.User;
import service.AuthenticationService;
import util.exception.AuthenticationException;
import util.exception.ServiceException;

/**
 * Login UI for user authentication
 */
public class LoginUI {
    private final AuthenticationService authService;
    
    public LoginUI(AuthenticationService authService) {
        this.authService = authService;
    }
    
    /**
     * Show login dialog and authenticate user
     * @return true if login successful, false if user cancelled
     */
    public boolean showLogin() {
        while (true) {
            // Create login panel
            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
            JTextField usernameField = new JTextField(20);
            JPasswordField passwordField = new JPasswordField(20);
            
            panel.add(new JLabel("Username:"));
            panel.add(usernameField);
            panel.add(new JLabel("Password:"));
            panel.add(passwordField);
            
            // Show login dialog
            int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Library Management System - Login",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            
            // User cancelled
            if (result != JOptionPane.OK_OPTION) {
                return false;
            }
            
            // Get credentials
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            // Attempt login
            try {
                User user = authService.login(username, password);
                
                // Show success message
                String roleName = user.isAdmin() ? "Administrator" : "Assistant";
                MessageDialog.showInfo(
                    "Login Successful!\n\n" +
                    "Welcome, " + user.getUsername() + "!\n" +
                    "Role: " + roleName
                );
                
                return true;
                
            } catch (AuthenticationException e) {
                MessageDialog.showError("Login Failed:\n" + e.getMessage());
                // Continue loop to show login again
                
            } catch (ServiceException e) {
                MessageDialog.showError("System Error:\n" + e.getMessage());
                return false;
            }
        }
    }
    
    /**
     * Show logout confirmation
     * @return true if user confirmed logout
     */
    public boolean confirmLogout() {
        User currentUser = authService.getCurrentUser();
        
        boolean confirm = MessageDialog.showConfirmation(
            "Are you sure you want to logout, " + currentUser.getUsername() + "?"
        );
        
        if (confirm) {
            authService.logout();
            MessageDialog.showInfo("You have been logged out successfully.");
            return true;
        }
        
        return false;
    }
}
