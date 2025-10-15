package dao;

import java.util.List;

import model.Book;
import util.exception.DataAccessException;

/**
 * DAO interface for book data access
 */
public interface BookDao {

    /**
     * Find a book by ID
     * @return Book or null if not found
     * @throws DataAccessException if access fails
     */
    Book findById(Integer bookId) throws DataAccessException;

    /**
     * Find all books
     * @throws DataAccessException if access fails
     */
    List<Book> findAll() throws DataAccessException;

    /**
     * Find books by title (partial match)
     * @throws DataAccessException if access fails
     */
    List<Book> findByTitle(String title) throws DataAccessException;

    /**
     * Find books by author (partial match)
     * @throws DataAccessException if access fails
     */
    List<Book> findByAuthor(String author) throws DataAccessException;

    /**
     * Find books by genre
     * @throws DataAccessException if access fails
     */
    List<Book> findByGenre(String genre) throws DataAccessException;

    /**
     * Create a new book
     * @throws DataAccessException if access fails
     */
    void create(Book book) throws DataAccessException;

    /**
     * Update an existing book
     * @throws DataAccessException if access fails
     */
    void update(Book book) throws DataAccessException;

    /**
     * Delete a book
     * @throws DataAccessException if access fails
     */
    void delete(Integer bookId) throws DataAccessException;
}
