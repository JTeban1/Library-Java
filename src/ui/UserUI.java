package ui;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import controller.UserController;
import model.User;
import model.UserRole;
import util.exception.BaseAppException;

/**
 * User Interface for User management operations
 */
public class UserUI {

    private final UserController userController;

    public UserUI(UserController userController) {
        this.userController = userController;
    }

    /**
     * Handle user management menu (Admin only)
     */
    public void handleUserMenu() {
        while (true) {
            int choice = MainMenu.showUserMenu();

            switch (choice) {
                case 1:
                    listAllUsers();
                    break;
                case 2:
                    addUser();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 0:
                    return; // Back to main menu
                default:
                    MessageDialog.showError("Invalid option. Please try again.");
            }
        }
    }

    /**
     * List all users (Admin only)
     */
    private void listAllUsers() {
        try {
            List<User> users = userController.listAllUsers();

            if (users.isEmpty()) {
                MessageDialog.showInfo("No users found.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Total Users: ").append(users.size()).append("\n\n");

            for (User user : users) {
                sb.append(formatUser(user)).append("\n\n");
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));

            JOptionPane.showMessageDialog(null, scrollPane, "All Users", JOptionPane.INFORMATION_MESSAGE);
        } catch (BaseAppException e) {
            MessageDialog.showError("Error: " + e.getMessage());
        }
    }

    /**
     * Add a new user (Admin only)
     */
    private void addUser() {
        try {
            // Get user ID
            String userId = MessageDialog.showInput("Enter User ID:");
            if (userId == null || userId.trim().isEmpty()) {
                return;
            }

            // Get username
            String username = MessageDialog.showInput("Enter Username:");
            if (username == null || username.trim().isEmpty()) {
                return;
            }

            // Get password
            JPasswordField passwordField = new JPasswordField();
            int result = JOptionPane.showConfirmDialog(null, passwordField, "Enter Password:", 
                                                       JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            String password = new String(passwordField.getPassword());
            if (password.trim().isEmpty()) {
                MessageDialog.showError("Password cannot be empty.");
                return;
            }

            // Get email
            String email = MessageDialog.showInput("Enter Email:");
            if (email == null || email.trim().isEmpty()) {
                return;
            }

            // Get role
            String[] roles = {"ASSISTANT", "ADMIN", "MEMBER"};
            String roleStr = (String) JOptionPane.showInputDialog(null, "Select User Role:", "User Role",
                    JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
            if (roleStr == null) {
                return;
            }
            UserRole role = UserRole.valueOf(roleStr);

            // Create user - ID will be auto-generated
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setEmail(email);
            user.setRole(role);
            userController.createUser(user);
            MessageDialog.showSuccess("User created successfully!");
            
        } catch (BaseAppException e) {
            MessageDialog.showError("Error: " + e.getMessage());
        }
    }

    /**
     * Update an existing user (Admin only)
     */
    private void updateUser() {
        try {
            String userId = MessageDialog.showInput("Enter User ID to update:");
            if (userId == null || userId.trim().isEmpty()) {
                return;
            }

            User existingUser = userController.getUser(userId);
            if (existingUser == null) {
                MessageDialog.showError("User not found.");
                return;
            }

            // Show current data
            MessageDialog.showInfo("Current User Data:\n" + formatUser(existingUser));

            // Get new username (optional)
            String username = MessageDialog.showInput("Enter new Username (or leave empty to keep current):");
            if (username != null && !username.trim().isEmpty()) {
                existingUser.setUsername(username);
            }

            // Get new password (optional)
            JPasswordField passwordField = new JPasswordField();
            int result = JOptionPane.showConfirmDialog(null, passwordField, 
                                                       "Enter new Password (or leave empty to keep current):", 
                                                       JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String password = new String(passwordField.getPassword());
                if (!password.trim().isEmpty()) {
                    existingUser.setPassword(password);
                }
            }

            // Get new email (optional)
            String email = MessageDialog.showInput("Enter new Email (or leave empty to keep current):");
            if (email != null && !email.trim().isEmpty()) {
                existingUser.setEmail(email);
            }

            // Get new role
            String[] roles = {"ASSISTANT", "ADMIN", "MEMBER"};
            String roleStr = (String) JOptionPane.showInputDialog(null, "Select new User Role:", "User Role",
                    JOptionPane.QUESTION_MESSAGE, null, roles, existingUser.getRole().toString());
            if (roleStr != null) {
                existingUser.setRole(UserRole.valueOf(roleStr));
            }

            userController.updateUser(existingUser);
            MessageDialog.showSuccess("User updated successfully!");
            
        } catch (BaseAppException e) {
            MessageDialog.showError("Error: " + e.getMessage());
        }
    }

    /**
     * Delete a user (Admin only)
     */
    private void deleteUser() {
        try {
            String userId = MessageDialog.showInput("Enter User ID to delete:");
            if (userId == null || userId.trim().isEmpty()) {
                return;
            }

            User user = userController.getUser(userId);
            if (user == null) {
                MessageDialog.showError("User not found.");
                return;
            }

            boolean confirm = MessageDialog.showConfirmation(
                    "Are you sure you want to delete this user?\n\n" + formatUser(user));

            if (confirm) {
                userController.deleteUser(userId);
                MessageDialog.showSuccess("User deleted successfully!");
            }
            
        } catch (BaseAppException e) {
            MessageDialog.showError("Error: " + e.getMessage());
        }
    }

    /**
     * Format user information for display
     */
    private String formatUser(User user) {
        return String.format(
                "User ID: %s\nUsername: %s\nEmail: %s\nRole: %s",
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}
