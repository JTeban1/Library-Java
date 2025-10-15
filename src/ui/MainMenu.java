package ui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import model.User;
import util.SessionManager;

/**
 * Main menu for the Library Management System
 */
public class MainMenu {

    /**
     * Display the main menu and get user choice (role-based)
     * @return menu option selected (1-7, 0 to exit)
     */
    public static int show() {
        SessionManager sessionManager = SessionManager.getInstance();
        User currentUser = sessionManager.getCurrentUser();
        
        List<String> optionsList = new ArrayList<>();
        
        // Staff options (Admin and Assistant)
        if (currentUser != null && (currentUser.isAdmin() || currentUser.isAssistant())) {
            optionsList.add("1. Book Management");
            optionsList.add("2. Loan Management");
            
            // Admin-only options
            if (currentUser.isAdmin()) {
                optionsList.add("3. User Management");
            }
            
            optionsList.add("4. Reports");
            optionsList.add("5. CSV Exports");
        } else {
            // Member options - limited access
            optionsList.add("1. Search Books");
            optionsList.add("2. View My Loans");
        }
        
        // Common options
        optionsList.add("6. Logout");
        optionsList.add("0. Exit");
        
        String[] options = optionsList.toArray(new String[0]);
        
        // Build menu with user info
        String title = "Library Management System - Main Menu\n" +
                      "Logged in as: " + (currentUser != null ? currentUser.getUsername() : "Unknown") + 
                      " (" + (currentUser != null ? currentUser.getRole() : "N/A") + ")";
        
        String menu = buildMenu(title, options);
        String input = JOptionPane.showInputDialog(null, menu, "Main Menu", JOptionPane.QUESTION_MESSAGE);
        
        if (input == null) {
            return 0; // User cancelled
        }
        
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    /**
     * Display the book management menu
     * @return menu option selected
     */
    public static int showBookMenu() {
        String[] options = {
            "1. List All Books",
            "2. Search Books",
            "3. Add New Book",
            "4. Update Book",
            "5. Delete Book",
            "0. Back to Main Menu"
        };
        
        return showSubMenu("Book Management", options);
    }

    /**
     * Display the member management menu
     * @return menu option selected
     */
    public static int showMemberMenu() {
        String[] options = {
            "1. List All Members",
            "2. List Active Members",
            "3. Add New Member",
            "4. Update Member",
            "5. Delete Member",
            "0. Back to Main Menu"
        };
        
        return showSubMenu("Member Management", options);
    }

    /**
     * Display the loan management menu
     * @return menu option selected
     */
    public static int showLoanMenu() {
        String[] options = {
            "1. Borrow Book",
            "2. Return Book",
            "3. Extend Loan",
            "4. View All Loans",
            "5. View Active Loans",
            "6. View Overdue Loans",
            "0. Back to Main Menu"
        };
        
        return showSubMenu("Loan Management", options);
    }

    /**
     * Display the user management menu
     * @return menu option selected
     */
    public static int showUserMenu() {
        String[] options = {
            "1. List All Users",
            "2. Add New User",
            "3. Update User",
            "4. Delete User",
            "0. Back to Main Menu"
        };
        
        return showSubMenu("User Management", options);
    }

    /**
     * Display the reports menu
     * @return menu option selected
     */
    public static int showReportsMenu() {
        String[] options = {
            "1. Books Report",
            "2. Members Report",
            "3. Loans Report",
            "4. Overdue Books Report",
            "0. Back to Main Menu"
        };
        
        return showSubMenu("Reports", options);
    }

    /**
     * Display search options menu
     * @return search option selected
     */
    public static int showSearchMenu() {
        String[] options = {
            "1. Search by Title",
            "2. Search by Author",
            "3. Search by Genre",
            "0. Back"
        };
        
        return showSubMenu("Search Books", options);
    }

    /**
     * Helper method to display a submenu
     */
    private static int showSubMenu(String title, String[] options) {
        String menu = buildMenu(title, options);
        String input = JOptionPane.showInputDialog(null, menu, title, JOptionPane.QUESTION_MESSAGE);
        
        if (input == null) {
            return 0; // User cancelled
        }
        
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    /**
     * Build a formatted menu string
     */
    private static String buildMenu(String title, String[] options) {
        StringBuilder menu = new StringBuilder();
        menu.append("═══════════════════════════════════\n");
        menu.append(title).append("\n");
        menu.append("═══════════════════════════════════\n\n");
        
        for (String option : options) {
            menu.append(option).append("\n");
        }
        
        menu.append("\nEnter your choice:");
        return menu.toString();
    }
}
