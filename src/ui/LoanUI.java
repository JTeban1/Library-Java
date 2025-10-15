package ui;

import java.time.LocalDate;
import java.util.List;

import controller.BookController;
import controller.LoanController;
import controller.UserController;
import model.Book;
import model.Loan;
import model.User;

/**
 * UI for loan management operations
 */
public class LoanUI {

    private final LoanController loanController;
    private final BookController bookController;
    private final UserController userController;

    public LoanUI(LoanController loanController, BookController bookController, UserController userController) {
        this.loanController = loanController;
        this.bookController = bookController;
        this.userController = userController;
    }

    /**
     * Handle loan management menu
     */
    public void handleLoanMenu() {
        boolean running = true;
        
        while (running) {
            int choice = MainMenu.showLoanMenu();
            
            switch (choice) {
                case 1:
                    borrowBook();
                    break;
                case 2:
                    returnBook();
                    break;
                case 3:
                    extendLoan();
                    break;
                case 4:
                    viewAllLoans();
                    break;
                case 5:
                    viewActiveLoans();
                    break;
                case 6:
                    viewOverdueLoans();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    MessageDialog.showError("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Borrow a book
     */
    private void borrowBook() {
        String bookIdStr = MessageDialog.showInput("Enter book ID:");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) return;
        
        String userIdStr = MessageDialog.showInput("Enter user ID:");
        if (userIdStr == null || userIdStr.trim().isEmpty()) return;
        
        try {
            Integer bookId = Integer.parseInt(bookIdStr);
            Integer userId = Integer.parseInt(userIdStr);
            
            Loan loan = new Loan();
            loan.setBookId(bookId);
            loan.setUserId(userId);
            loan.setLoanDate(LocalDate.now());
            
            if (loanController.borrowBook(loan)) {
                MessageDialog.showSuccess("Book borrowed successfully!");
            }
        } catch (NumberFormatException e) {
            MessageDialog.showError("Invalid ID format. Please enter numbers only.");
        }
    }

    /**
     * Return a book
     */
    private void returnBook() {
        String loanId = MessageDialog.showInput("Enter loan ID:");
        if (loanId == null || loanId.trim().isEmpty()) return;
        
        Loan loan = loanController.getLoan(loanId);
        if (loan == null) {
            MessageDialog.showError("Loan not found.");
            return;
        }
        
        String message = "Confirm return for:\n" + formatLoan(loan);
        if (MessageDialog.showConfirmation(message)) {
            if (loanController.returnBook(loanId)) {
                MessageDialog.showSuccess("Book returned successfully!");
            }
        }
    }

    /**
     * Extend a loan
     */
    private void extendLoan() {
        String loanId = MessageDialog.showInput("Enter loan ID:");
        if (loanId == null || loanId.trim().isEmpty()) return;
        
        String daysStr = MessageDialog.showInput("Enter extension duration (days):", "7");
        if (daysStr == null || daysStr.trim().isEmpty()) return;
        
        try {
            int days = Integer.parseInt(daysStr);
            if (days <= 0) {
                MessageDialog.showError("Extension duration must be positive.");
                return;
            }
            
            if (loanController.extendLoan(loanId, days)) {
                MessageDialog.showSuccess("Loan extended by " + days + " days!");
            }
        } catch (NumberFormatException e) {
            MessageDialog.showError("Invalid number format.");
        }
    }

    /**
     * View all loans
     */
    private void viewAllLoans() {
        List<Loan> loans = loanController.listAllLoans();
        displayLoans(loans, "All Loans");
    }

    /**
     * View active loans
     */
    private void viewActiveLoans() {
        List<Loan> loans = loanController.listActiveLoans();
        displayLoans(loans, "Active Loans");
    }

    /**
     * View overdue loans
     */
    private void viewOverdueLoans() {
        List<Loan> loans = loanController.listOverdueLoans();
        displayLoans(loans, "Overdue Loans");
    }

    /**
     * Display list of loans
     */
    private void displayLoans(List<Loan> loans, String title) {
        if (loans.isEmpty()) {
            MessageDialog.showInfo("No loans found.");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" - Total: ").append(loans.size()).append("\n\n");
        
        for (Loan loan : loans) {
            sb.append(formatLoanDetailed(loan)).append("\n");
        }
        
        MessageDialog.showInfo(sb.toString());
    }

    /**
     * Format loan for display
     */
    private String formatLoan(Loan loan) {
        return String.format(
            "Loan ID: %s\nBook ID: %s\nUser ID: %s\nLoan Date: %s\nStatus: %s",
            loan.getLoanId(),
            loan.getBookId(),
            loan.getUserId(),
            loan.getLoanDate(),
            loan.getStatus()
        );
    }

    /**
     * Format loan with detailed information
     */
    private String formatLoanDetailed(Loan loan) {
        StringBuilder sb = new StringBuilder();
        sb.append("Loan ID: ").append(loan.getLoanId()).append("\n");
        
        // Get book details
        Book book = bookController.getBook(String.valueOf(loan.getBookId()));
        if (book != null) {
            sb.append("Book: ").append(book.getTitle()).append(" by ").append(book.getAuthor()).append("\n");
        } else {
            sb.append("Book ID: ").append(loan.getBookId()).append("\n");
        }
        
        // Get user details
        User user = userController.getUser(String.valueOf(loan.getUserId()));
        if (user != null) {
            sb.append("User: ").append(user.getFullName()).append("\n");
        } else {
            sb.append("User ID: ").append(loan.getUserId()).append("\n");
        }
        
        sb.append("Loan Date: ").append(loan.getLoanDate()).append("\n");
        sb.append("Status: ").append(loan.getStatus()).append("\n");
        
        if (loan.getReturnDate() != null) {
            sb.append("Return Date: ").append(loan.getReturnDate()).append("\n");
        }
        
        sb.append("───────────────────────────────");
        return sb.toString();
    }

    /**
     * Show loans for current member
     * Members need to provide their user ID to view loans
     */
    public void showMemberLoans() {
        String userIdStr = MessageDialog.showInput(
            "Enter your User ID to view your loans:\n" +
            "(If you don't know your user ID, please contact library staff)"
        );
        
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            return;
        }
        
        try {
            List<Loan> loans = loanController.listLoansByUser(userIdStr);
            
            if (loans.isEmpty()) {
                MessageDialog.showInfo("No loans found for User ID: " + userIdStr);
            } else {
                displayLoans(loans, "Your Loans");
            }
        } catch (NumberFormatException e) {
            MessageDialog.showError("Invalid User ID format. Please enter a valid number.");
        } catch (Exception e) {
            MessageDialog.showError("Error retrieving loans: " + e.getMessage());
        }
    }
}
