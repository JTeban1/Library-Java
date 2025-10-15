import javax.swing.UIManager;

import controller.BookController;
import controller.ExportController;
import controller.LoanController;
import controller.UserController;
import dao.BookDao;
import dao.LoanDao;
import dao.UserDao;
import dao.impl.JdbcBookDao;
import dao.impl.JdbcLoanDao;
import dao.impl.JdbcUserDao;
import model.User;
import service.AuthenticationService;
import service.BookService;
import service.LoanService;
import service.UserService;
import ui.BookUI;
import ui.ExportUI;
import ui.LoanUI;
import ui.LoginUI;
import ui.MainMenu;
import ui.MessageDialog;
import ui.ReportsUI;
import ui.UserUI;
import util.DatabaseConnection;
import util.SessionManager;

/**
 * Main application entry point
 * Library Management System with JOptionPane UI
 */
public class App {
    public static void main(String[] args) {
        // Set Look and Feel for better UI appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel if system LAF fails
        }
        
        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            MessageDialog.showError(
                "Database connection failed!\n\n" +
                "Please check your database.properties configuration:\n" +
                "- Verify database URL, username, and password\n" +
                "- Ensure MySQL server is running\n" +
                "- Check that the database schema exists"
            );
            System.exit(1);
        }
        
        // Initialize DAOs
        BookDao bookDao = new JdbcBookDao();
        UserDao userDao = new JdbcUserDao();
        LoanDao loanDao = new JdbcLoanDao();
        
        // Initialize Services
        BookService bookService = new BookService(bookDao);
        UserService userService = new UserService(userDao);
        LoanService loanService = new LoanService(loanDao, bookDao, userDao, bookService, userService);
        AuthenticationService authService = new AuthenticationService(userDao);
        
        // Initialize Controllers
        BookController bookController = new BookController(bookService);
        UserController userController = new UserController(userService);
        LoanController loanController = new LoanController(loanService);
        ExportController exportController = new ExportController(bookService, loanService);
        
        // Initialize UI Components
        BookUI bookUI = new BookUI(bookController);
        LoanUI loanUI = new LoanUI(loanController, bookController, userController);
        UserUI userUI = new UserUI(userController);
        ReportsUI reportsUI = new ReportsUI(bookController, userController, loanController);
        ExportUI exportUI = new ExportUI(exportController);
        LoginUI loginUI = new LoginUI(authService);
        
        // Show welcome message
        MessageDialog.showInfo(
            "Welcome to Library Management System!\n\n" +
            "✓ Database connected successfully\n" +
            "✓ All components initialized\n\n" +
            "Please login to continue."
        );
        
        // Show login screen
        boolean loggedIn = loginUI.showLogin();
        if (!loggedIn) {
            MessageDialog.showInfo("Login cancelled. Exiting application.");
            System.exit(0);
        }
        
        // Main application loop
        SessionManager sessionManager = SessionManager.getInstance();
        while (true) {
            int choice = MainMenu.show();
            User currentUser = sessionManager.getCurrentUser();
            boolean isStaff = currentUser != null && (currentUser.isAdmin() || currentUser.isAssistant());
            
            switch (choice) {
                case 1:
                    if (isStaff) {
                        bookUI.handleBookMenu();
                    } else {
                        // Member: Search books only
                        bookUI.searchBooks();
                    }
                    break;
                case 2:
                    if (isStaff) {
                        loanUI.handleLoanMenu();
                    } else {
                        // Member: View own loans
                        loanUI.showMemberLoans();
                    }
                    break;
                case 3:
                    // User Management - Admin only
                    if (isStaff && currentUser != null && currentUser.isAdmin()) {
                        userUI.handleUserMenu();
                    }
                    break;
                case 4:
                    if (isStaff) {
                        reportsUI.handleReportsMenu();
                    }
                    break;
                case 5:
                    // CSV Exports - Admin and Assistant only
                    if (isStaff) {
                        exportUI.handleExportMenu();
                    }
                    break;
                case 6:
                    // Logout
                    if (loginUI.confirmLogout()) {
                        // Show login again
                        loggedIn = loginUI.showLogin();
                        if (!loggedIn) {
                            MessageDialog.showInfo("Login cancelled. Exiting application.");
                            System.exit(0);
                        }
                    }
                    break;
                case 0:
                    // Exit application
                    boolean confirm = MessageDialog.showConfirmation(
                        "Are you sure you want to exit?"
                    );
                    if (confirm) {
                        MessageDialog.showInfo("Thank you for using Library Management System!\nGoodbye!");
                        System.exit(0);
                    }
                    break;
                default:
                    MessageDialog.showError("Invalid option. Please try again.");
            }
        }
    }
}
