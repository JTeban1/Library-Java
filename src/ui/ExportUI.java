package ui;

import javax.swing.JOptionPane;

import controller.ExportController;
import util.exception.ServiceException;

/**
 * User Interface for CSV Export operations
 */
public class ExportUI {

    private final ExportController exportController;

    public ExportUI(ExportController exportController) {
        this.exportController = exportController;
    }

    /**
     * Handle export menu
     */
    public void handleExportMenu() {
        while (true) {
            int choice = showExportMenu();

            switch (choice) {
                case 1:
                    exportBooks();
                    break;
                case 2:
                    exportOverdueLoans();
                    break;
                case 0:
                    return; // Back to main menu
                default:
                    MessageDialog.showError("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Show export menu
     * @return Selected option
     */
    private int showExportMenu() {
        String title = "CSV Export Menu\n" +
                      "═══════════════════════════════════════";
        
        String[] options = {
            "1. Export Current Books",
            "2. Export Overdue Loans",
            "0. Back to Main Menu"
        };

        String message = String.join("\n", options);

        String input = (String) JOptionPane.showInputDialog(
            null,
            message,
            title,
            JOptionPane.QUESTION_MESSAGE,
            null,
            null,
            null
        );

        if (input == null || input.trim().isEmpty()) {
            return 0; // User cancelled or closed dialog
        }

        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1; // Invalid input
        }
    }

    /**
     * Export all books to CSV
     */
    private void exportBooks() {
        try {
            String filePath = exportController.exportBooks();
            
            String message = String.format(
                "✅ Books exported successfully!\n\n" +
                "File: %s\n\n" +
                "The CSV file contains all books in the library with:\n" +
                "• Book ID\n" +
                "• Title\n" +
                "• Author\n" +
                "• ISBN\n" +
                "• Publisher\n" +
                "• Year Published\n" +
                "• Genre\n" +
                "• Availability Status",
                filePath
            );
            
            MessageDialog.showSuccess(message);
            
        } catch (ServiceException e) {
            MessageDialog.showError("Export failed: " + e.getMessage());
        } catch (Exception e) {
            MessageDialog.showError("Unexpected error during export: " + e.getMessage());
        }
    }

    /**
     * Export overdue loans to CSV
     */
    private void exportOverdueLoans() {
        try {
            String filePath = exportController.exportOverdueLoans();
            
            String message = String.format(
                "✅ Overdue loans exported successfully!\n\n" +
                "File: %s\n\n" +
                "The CSV file contains all overdue loans with:\n" +
                "• Loan ID\n" +
                "• Book ID\n" +
                "• User ID\n" +
                "• Loan Date\n" +
                "• Expected Due Date\n" +
                "• Days Overdue\n" +
                "• Return Date\n" +
                "• Status",
                filePath
            );
            
            MessageDialog.showSuccess(message);
            
        } catch (ServiceException e) {
            MessageDialog.showError("Export failed: " + e.getMessage());
        } catch (Exception e) {
            MessageDialog.showError("Unexpected error during export: " + e.getMessage());
        }
    }
}
