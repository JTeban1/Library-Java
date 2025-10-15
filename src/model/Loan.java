package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entity representing a book loan
 */
public class Loan {
    private Integer loanId;
    private Integer bookId;
    private Integer userId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;

    // Default loan period in days
    public static final int DEFAULT_LOAN_PERIOD = 14;

    public Loan() {
        this.loanDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(DEFAULT_LOAN_PERIOD);
        this.status = LoanStatus.ACTIVE;
    }

    public Loan(Integer loanId, Integer bookId, Integer userId, LocalDate loanDate) {
        this.loanId = loanId;
        this.bookId = bookId;
        this.userId = userId;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(DEFAULT_LOAN_PERIOD);
        this.status = LoanStatus.ACTIVE;
    }

    public Loan(Integer loanId, Integer bookId, Integer userId, LocalDate loanDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.bookId = bookId;
        this.userId = userId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = LoanStatus.ACTIVE;
    }

    // Getters and Setters
    public Integer getLoanId() {
        return loanId;
    }

    public void setLoanId(Integer loanId) {
        this.loanId = loanId;
    }

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    /**
     * Check if the loan is active
     */
    public boolean isActive() {
        return status == LoanStatus.ACTIVE;
    }

    /**
     * Check if the loan is overdue
     */
    public boolean isOverdue() {
        return status == LoanStatus.ACTIVE && dueDate != null && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Get days until due (negative if overdue)
     */
    public long getDaysUntilDue() {
        if (dueDate == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    /**
     * Extend the due date by specified number of days
     */
    public void extendDueDate(int days) {
        if (dueDate != null) {
            this.dueDate = this.dueDate.plusDays(days);
        }
    }

    /**
     * Mark the loan as returned
     */
    public void markAsReturned() {
        this.returnDate = LocalDate.now();
        this.status = LoanStatus.RETURNED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Loan loan = (Loan) o;
        return Objects.equals(loanId, loan.loanId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(loanId);
    }

    @Override
    public String toString() {
        return "Loan{" +
                "loanId=" + loanId +
                ", bookId=" + bookId +
                ", userId=" + userId +
                ", loanDate=" + loanDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", status=" + status +
                '}';
    }
}
