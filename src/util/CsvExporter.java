package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import model.Book;
import model.Loan;

/**
 * Utility class for exporting data to CSV files
 */
public class CsvExporter {

    private static final String EXPORT_DIR = "data/exports";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Export books to CSV file
     * @param books List of books to export
     * @return Path to the generated CSV file
     * @throws IOException if file creation fails
     */
    public static String exportBooks(List<Book> books) throws IOException {
        // Ensure export directory exists
        File exportDir = new File(EXPORT_DIR);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Generate filename with timestamp
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String filename = EXPORT_DIR + "/books_" + timestamp + ".csv";

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filename)))) {
            // Write header
            writer.println("Book ID,Title,Author,ISBN,Publisher,Year Published,Genre,Availability Status");

            // Write data
            for (Book book : books) {
                writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\",%s%n",
                    book.getBookId(),
                    escapeCsv(book.getTitle()),
                    escapeCsv(book.getAuthor()),
                    book.getIsbn(),
                    escapeCsv(book.getPublisher()),
                    book.getYearPublished(),
                    escapeCsv(book.getGenre()),
                    book.getAvailabilityStatus()
                );
            }
        }

        // Log the export
        AuditLogger.logReportGeneration("BOOKS_CSV_EXPORT - File: " + filename);

        return filename;
    }

    /**
     * Export overdue loans to CSV file
     * @param overdueLoans List of overdue loans to export
     * @return Path to the generated CSV file
     * @throws IOException if file creation fails
     */
    public static String exportOverdueLoans(List<Loan> overdueLoans) throws IOException {
        // Ensure export directory exists
        File exportDir = new File(EXPORT_DIR);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Generate filename with timestamp
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String filename = EXPORT_DIR + "/overdue_loans_" + timestamp + ".csv";

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filename)))) {
            // Write header
            writer.println("Loan ID,Book ID,User ID,Loan Date,Due Date,Days Overdue,Return Date,Status");

            // Write data
            LocalDate today = LocalDate.now();
            
            for (Loan loan : overdueLoans) {
                // Use actual due date from the loan
                LocalDate dueDate = loan.getDueDate();
                
                // Calculate days overdue
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
                
                // Format return date (if exists)
                String returnDateStr = loan.getReturnDate() != null 
                    ? loan.getReturnDate().format(DATE_FORMAT) 
                    : "Not Returned";
                
                writer.printf("%d,%d,%d,%s,%s,%d,%s,%s%n",
                    loan.getLoanId(),
                    loan.getBookId(),
                    loan.getUserId(),
                    loan.getLoanDate().format(DATE_FORMAT),
                    dueDate.format(DATE_FORMAT),
                    daysOverdue,
                    returnDateStr,
                    loan.getStatus()
                );
            }
        }

        // Log the export
        AuditLogger.logReportGeneration("OVERDUE_LOANS_CSV_EXPORT - File: " + filename);

        return filename;
    }

    /**
     * Escape special characters in CSV fields
     * @param value String to escape
     * @return Escaped string
     */
    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "\"\"");
    }

    /**
     * Get the export directory path
     * @return Export directory path
     */
    public static String getExportDirectory() {
        return EXPORT_DIR;
    }
}
