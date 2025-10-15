package ui;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import controller.BookController;
import controller.LoanController;
import controller.UserController;
import model.AvailabilityStatus;
import model.Book;
import model.Loan;
import model.LoanStatus;
import model.User;
import util.AuditLogger;

/**
 * User Interface for Reports and Statistics
 */
public class ReportsUI {

    private final BookController bookController;
    private final UserController userController;
    private final LoanController loanController;

    public ReportsUI(BookController bookController, UserController userController,
                     LoanController loanController) {
        this.bookController = bookController;
        this.userController = userController;
        this.loanController = loanController;
    }

    /**
     * Handle reports menu
     */
    public void handleReportsMenu() {
        while (true) {
            int choice = MainMenu.showReportsMenu();

            switch (choice) {
                case 1:
                    AuditLogger.logReportGeneration("BOOKS_REPORT");
                    showBooksReport();
                    break;
                case 2:
                    AuditLogger.logReportGeneration("MEMBERS_REPORT");
                    showMembersReport();
                    break;
                case 3:
                    AuditLogger.logReportGeneration("LOANS_REPORT");
                    showLoansReport();
                    break;
                case 4:
                    AuditLogger.logReportGeneration("OVERDUE_REPORT");
                    showOverdueReport();
                    break;
                case 5:
                    AuditLogger.logReportGeneration("POPULAR_BOOKS_REPORT");
                    showPopularBooksReport();
                    break;
                case 0:
                    return; // Back to main menu
                default:
                    MessageDialog.showError("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Show books report
     */
    private void showBooksReport() {
        List<Book> books = bookController.listAllBooks();

        if (books.isEmpty()) {
            MessageDialog.showInfo("No books found.");
            return;
        }

        // Calculate statistics
        long totalBooks = books.size();
        long availableBooks = books.stream().filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE).count();
        long loanedBooks = books.stream().filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.LOANED).count();
        long reservedBooks = books.stream().filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.RESERVED).count();
        long maintenanceBooks = books.stream().filter(b -> b.getAvailabilityStatus() == AvailabilityStatus.MAINTENANCE).count();

        // Group by genre
        Map<String, Long> booksByGenre = books.stream()
                .collect(Collectors.groupingBy(Book::getGenre, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("           BOOKS REPORT\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Total Books: ").append(totalBooks).append("\n");
        sb.append("Available: ").append(availableBooks).append("\n");
        sb.append("Loaned: ").append(loanedBooks).append("\n");
        sb.append("Reserved: ").append(reservedBooks).append("\n");
        sb.append("Maintenance: ").append(maintenanceBooks).append("\n\n");

        sb.append("───────────────────────────────────────\n");
        sb.append("Books by Genre:\n");
        sb.append("───────────────────────────────────────\n");
        booksByGenre.forEach((genre, count) ->
                sb.append(String.format("%-20s: %d\n", genre, count))
        );

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Books Report", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show members report
     */
    private void showMembersReport() {
        List<User> members = userController.listAllUsers();

        if (members.isEmpty()) {
            MessageDialog.showInfo("No members found.");
            return;
        }

        long totalMembers = members.size();
        long activeMembers = members.stream().filter(m -> "ACTIVE".equals(m.getStatus())).count();
        long suspendedMembers = members.stream().filter(m -> "SUSPENDED".equals(m.getStatus())).count();
        long inactiveMembers = members.stream().filter(m -> "INACTIVE".equals(m.getStatus())).count();

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("          MEMBERS REPORT\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Total Members: ").append(totalMembers).append("\n");
        sb.append("Active: ").append(activeMembers).append("\n");
        sb.append("Suspended: ").append(suspendedMembers).append("\n");
        sb.append("Inactive: ").append(inactiveMembers).append("\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(400, 250));

        JOptionPane.showMessageDialog(null, scrollPane, "Members Report", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show loans report
     */
    private void showLoansReport() {
        List<Loan> loans = loanController.listAllLoans();

        if (loans.isEmpty()) {
            MessageDialog.showInfo("No loans found.");
            return;
        }

        long totalLoans = loans.size();
        long activeLoans = loans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
        long returnedLoans = loans.stream().filter(l -> l.getStatus() == LoanStatus.RETURNED).count();
        long overdueLoans = loans.stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).count();
        long lostLoans = 0; // Not tracking lost loans in current enum

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("           LOANS REPORT\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Total Loans: ").append(totalLoans).append("\n");
        sb.append("Active: ").append(activeLoans).append("\n");
        sb.append("Returned: ").append(returnedLoans).append("\n");
        sb.append("Overdue: ").append(overdueLoans).append("\n");
        sb.append("Lost: ").append(lostLoans).append("\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(400, 250));

        JOptionPane.showMessageDialog(null, scrollPane, "Loans Report", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show overdue loans report
     */
    private void showOverdueReport() {
        List<Loan> overdueLoans = loanController.listOverdueLoans();

        if (overdueLoans.isEmpty()) {
            MessageDialog.showInfo("No overdue loans found. Great!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("        OVERDUE LOANS REPORT\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("Total Overdue Loans: ").append(overdueLoans.size()).append("\n\n");

        for (Loan loan : overdueLoans) {
            // Get book and member details
            Book book = bookController.getBook(String.valueOf(loan.getBookId()));
            User user = userController.getUser(String.valueOf(loan.getUserId()));

            sb.append("───────────────────────────────────────\n");
            sb.append("Loan ID: ").append(loan.getLoanId()).append("\n");
            sb.append("Book: ").append(book != null ? book.getTitle() : "Unknown").append("\n");
            sb.append("User: ").append(user != null ? user.getFullName() : "Unknown").append("\n");
            sb.append("Loan Date: ").append(loan.getLoanDate()).append("\n");
            sb.append("Status: ⚠ OVERDUE\n\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Overdue Loans Report", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Show popular books report (most borrowed)
     */
    private void showPopularBooksReport() {
        List<Loan> allLoans = loanController.listAllLoans();
        List<Book> allBooks = bookController.listAllBooks();

        if (allLoans.isEmpty()) {
            MessageDialog.showInfo("No loan history available.");
            return;
        }

        // Count loans per book
        Map<Integer, Long> loanCountByBook = allLoans.stream()
                .collect(Collectors.groupingBy(Loan::getBookId, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("       POPULAR BOOKS REPORT\n");
        sb.append("═══════════════════════════════════════\n\n");

        // Sort by loan count (descending) and display top 10
        loanCountByBook.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    Integer bookId = entry.getKey();
                    Long count = entry.getValue();
                    Book book = allBooks.stream()
                            .filter(b -> b.getBookId().equals(bookId))
                            .findFirst()
                            .orElse(null);

                    if (book != null) {
                        sb.append(String.format(" %s\n", book.getTitle()));
                        sb.append(String.format("   Author: %s\n", book.getAuthor()));
                        sb.append(String.format("   Times Borrowed: %d\n\n", count));
                    }
                });

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));

        JOptionPane.showMessageDialog(null, scrollPane, "Popular Books Report", JOptionPane.INFORMATION_MESSAGE);
    }
}
