package controller;

import java.io.IOException;
import java.util.List;

import model.Book;
import model.Loan;
import service.BookService;
import service.LoanService;
import util.CsvExporter;
import util.exception.ServiceException;

/**
 * Controller for CSV export operations
 */
public class ExportController {

    private final BookService bookService;
    private final LoanService loanService;

    public ExportController(BookService bookService, LoanService loanService) {
        this.bookService = bookService;
        this.loanService = loanService;
    }

    /**
     * Export all books to CSV
     * @return Path to the generated CSV file
     * @throws ServiceException if export fails
     */
    public String exportBooks() {
        try {
            List<Book> books = bookService.listAllBooks();
            
            if (books.isEmpty()) {
                throw new ServiceException("No books found to export");
            }
            
            String filePath = CsvExporter.exportBooks(books);
            return filePath;
            
        } catch (IOException e) {
            throw new ServiceException("Error exporting books to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Export overdue loans to CSV
     * @return Path to the generated CSV file
     * @throws ServiceException if export fails
     */
    public String exportOverdueLoans() {
        try {
            List<Loan> overdueLoans = loanService.listOverdueLoans();
            
            if (overdueLoans.isEmpty()) {
                throw new ServiceException("No overdue loans found to export");
            }
            
            String filePath = CsvExporter.exportOverdueLoans(overdueLoans);
            return filePath;
            
        } catch (IOException e) {
            throw new ServiceException("Error exporting overdue loans to CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Get the export directory path
     * @return Export directory path
     */
    public String getExportDirectory() {
        return CsvExporter.getExportDirectory();
    }
}
