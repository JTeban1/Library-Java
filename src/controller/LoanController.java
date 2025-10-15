package controller;

import java.util.List;

import model.Loan;
import service.LoanService;
import util.exception.BaseAppException;

/**
 * Controller for loan operations
 * Handles user requests and coordinates with LoanService
 */
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    /**
     * Create a new loan (borrow a book)
     * @return true if successful, false otherwise
     */
    public boolean borrowBook(Loan loan) {
        try {
            loanService.createLoan(loan);
            return true;
        } catch (BaseAppException e) {
            return false;
        }
    }

    /**
     * Return a book
     * @return true if successful, false otherwise
     */
    public boolean returnBook(String loanId) {
        try {
            Integer id = Integer.parseInt(loanId);
            loanService.returnBook(id);
            return true;
        } catch (NumberFormatException e) {
            return false;
        } catch (BaseAppException e) {
            return false;
        }
    }

    /**
     * Get a loan by ID
     * @return Loan or null if error occurs
     */
    public Loan getLoan(String loanId) {
        try {
            Integer id = Integer.parseInt(loanId);
            return loanService.getLoan(id);
        } catch (NumberFormatException e) {
            return null;
        } catch (BaseAppException e) {
            return null;
        }
    }

    /**
     * List all loans
     * @return List of loans (may be empty)
     */
    public List<Loan> listAllLoans() {
        try {
            return loanService.listAllLoans();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * List active loans
     * @return List of active loans (may be empty)
     */
    public List<Loan> listActiveLoans() {
        try {
            return loanService.listActiveLoans();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * List overdue loans
     * @return List of overdue loans (may be empty)
     */
    public List<Loan> listOverdueLoans() {
        try {
            return loanService.listOverdueLoans();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * List loans by user
     * @return List of loans (may be empty)
     */
    public List<Loan> listLoansByUser(String userId) {
        try {
            Integer id = Integer.parseInt(userId);
            return loanService.listLoansByUser(id);
        } catch (NumberFormatException e) {
            return List.of();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * List loans by book
     * @return List of loans (may be empty)
     */
    public List<Loan> listLoansByBook(String bookId) {
        try {
            Integer id = Integer.parseInt(bookId);
            return loanService.listLoansByBook(id);
        } catch (NumberFormatException e) {
            return List.of();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * Extend a loan
     * @return true if successful, false otherwise
     */
    public boolean extendLoan(String loanId, int days) {
        try {
            Integer id = Integer.parseInt(loanId);
            loanService.extendLoan(id, days);
            return true;
        } catch (NumberFormatException e) {
            return false;
        } catch (BaseAppException e) {
            return false;
        }
    }
}
