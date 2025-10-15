package controller;

import java.util.List;

import model.Book;
import service.BookService;
import util.exception.BaseAppException;

/**
 * Controller for book operations
 * Handles user requests and coordinates with BookService
 */
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Get a book by ID
     * @return Book or null if error occurs
     */
    public Book getBook(String bookId) {
        try {
            Integer id = Integer.parseInt(bookId);
            return bookService.getBook(id);
        } catch (NumberFormatException e) {
            return null;
        } catch (BaseAppException e) {
            return null;
        }
    }

    /**
     * List all books
     * @return List of books (may be empty)
     */
    public List<Book> listAllBooks() {
        try {
            return bookService.listAllBooks();
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * Search books by title
     * @return List of books (may be empty)
     */
    public List<Book> searchByTitle(String title) {
        try {
            return bookService.searchByTitle(title);
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * Search books by author
     * @return List of books (may be empty)
     */
    public List<Book> searchByAuthor(String author) {
        try {
            return bookService.searchByAuthor(author);
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * Search books by genre
     * @return List of books (may be empty)
     */
    public List<Book> searchByGenre(String genre) {
        try {
            return bookService.searchByGenre(genre);
        } catch (BaseAppException e) {
            return List.of();
        }
    }

    /**
     * Create a new book
     * @return true if successful, false otherwise
     */
    public boolean createBook(Book book) {
        try {
            bookService.createBook(book);
            return true;
        } catch (BaseAppException e) {
            return false;
        }
    }

    /**
     * Update a book
     * @return true if successful, false otherwise
     */
    public boolean updateBook(Book book) {
        try {
            bookService.updateBook(book);
            return true;
        } catch (BaseAppException e) {
            return false;
        }
    }

    /**
     * Delete a book
     * @return true if successful, false otherwise
     */
    public boolean deleteBook(String bookId) {
        try {
            Integer id = Integer.parseInt(bookId);
            bookService.deleteBook(id);
            return true;
        } catch (NumberFormatException e) {
            return false;
        } catch (BaseAppException e) {
            return false;
        }
    }
}
