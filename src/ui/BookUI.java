package ui;

import java.util.List;

import controller.BookController;
import model.Book;

/**
 * UI for book management operations
 */
public class BookUI {

    private final BookController bookController;

    public BookUI(BookController bookController) {
        this.bookController = bookController;
    }

    /**
     * Handle book management menu
     */
    public void handleBookMenu() {
        boolean running = true;
        
        while (running) {
            int choice = MainMenu.showBookMenu();
            
            switch (choice) {
                case 1:
                    listAllBooks();
                    break;
                case 2:
                    searchBooks();
                    break;
                case 3:
                    addBook();
                    break;
                case 4:
                    updateBook();
                    break;
                case 5:
                    deleteBook();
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
     * List all books
     */
    private void listAllBooks() {
        List<Book> books = bookController.listAllBooks();
        
        if (books.isEmpty()) {
            MessageDialog.showInfo("No books found in the system.");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Total Books: ").append(books.size()).append("\n\n");
        
        for (Book book : books) {
            sb.append(formatBook(book)).append("\n");
        }
        
        MessageDialog.showInfo(sb.toString());
    }

    /**
     * Search books (public for member access)
     */
    public void searchBooks() {
        int searchChoice = MainMenu.showSearchMenu();
        List<Book> books = null;
        String searchTerm;
        
        switch (searchChoice) {
            case 1: // By title
                searchTerm = MessageDialog.showInput("Enter book title:");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    books = bookController.searchByTitle(searchTerm);
                }
                break;
            case 2: // By author
                searchTerm = MessageDialog.showInput("Enter author name:");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    books = bookController.searchByAuthor(searchTerm);
                }
                break;
            case 3: // By genre
                searchTerm = MessageDialog.showInput("Enter genre:");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    books = bookController.searchByGenre(searchTerm);
                }
                break;
            case 0:
                return;
            default:
                MessageDialog.showError("Invalid search option.");
                return;
        }
        
        if (books == null) {
            return;
        }
        
        if (books.isEmpty()) {
            MessageDialog.showInfo("No books found matching your search.");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Found ").append(books.size()).append(" book(s):\n\n");
        
        for (Book book : books) {
            sb.append(formatBook(book)).append("\n");
        }
        
        MessageDialog.showInfo(sb.toString());
    }

    /**
     * Add a new book
     */
    private void addBook() {
        String title = MessageDialog.showInput("Enter book title:");
        if (title == null || title.trim().isEmpty()) return;
        
        String author = MessageDialog.showInput("Enter author name:");
        if (author == null || author.trim().isEmpty()) return;
        
        String isbn = MessageDialog.showInput("Enter ISBN:");
        if (isbn == null || isbn.trim().isEmpty()) return;
        
        String publisher = MessageDialog.showInput("Enter publisher:");
        String yearStr = MessageDialog.showInput("Enter year published:");
        String genre = MessageDialog.showInput("Enter genre:");
        
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPublisher(publisher);
        book.setGenre(genre);
        
        if (yearStr != null && !yearStr.trim().isEmpty()) {
            try {
                book.setYearPublished(Integer.parseInt(yearStr));
            } catch (NumberFormatException e) {
                MessageDialog.showError("Invalid year format.");
                return;
            }
        }
        
        if (bookController.createBook(book)) {
            MessageDialog.showSuccess("Book added successfully!");
        }
    }

    /**
     * Update a book
     */
    private void updateBook() {
        String bookId = MessageDialog.showInput("Enter book ID to update:");
        if (bookId == null || bookId.trim().isEmpty()) return;
        
        Book book = bookController.getBook(bookId);
        if (book == null) {
            MessageDialog.showError("Book not found.");
            return;
        }
        
        MessageDialog.showInfo("Current details:\n" + formatBook(book));
        
        String title = MessageDialog.showInput("Enter new title (or leave empty to keep current):", book.getTitle());
        if (title != null && !title.trim().isEmpty()) {
            book.setTitle(title);
        }
        
        String author = MessageDialog.showInput("Enter new author (or leave empty to keep current):", book.getAuthor());
        if (author != null && !author.trim().isEmpty()) {
            book.setAuthor(author);
        }
        
        if (bookController.updateBook(book)) {
            MessageDialog.showSuccess("Book updated successfully!");
        }
    }

    /**
     * Delete a book
     */
    private void deleteBook() {
        String bookId = MessageDialog.showInput("Enter book ID to delete:");
        if (bookId == null || bookId.trim().isEmpty()) return;
        
        Book book = bookController.getBook(bookId);
        if (book == null) {
            MessageDialog.showError("Book not found.");
            return;
        }
        
        String message = "Are you sure you want to delete this book?\n\n" + formatBook(book);
        if (MessageDialog.showConfirmation(message)) {
            if (bookController.deleteBook(bookId)) {
                MessageDialog.showSuccess("Book deleted successfully!");
            }
        }
    }

    /**
     * Format book for display
     */
    private String formatBook(Book book) {
        return String.format(
            "ID: %s\nTitle: %s\nAuthor: %s\nISBN: %s\nPublisher: %s\nYear: %s\nGenre: %s\nStatus: %s\n" +
            "───────────────────────────────",
            book.getBookId(),
            book.getTitle(),
            book.getAuthor(),
            book.getIsbn(),
            book.getPublisher() != null ? book.getPublisher() : "N/A",
            book.getYearPublished() != null ? book.getYearPublished() : "N/A",
            book.getGenre() != null ? book.getGenre() : "N/A",
            book.getAvailabilityStatus()
        );
    }
}
