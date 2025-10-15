package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.BookDao;
import model.AvailabilityStatus;
import model.Book;
import util.DatabaseConnection;
import util.exception.DataAccessException;

/**
 * JDBC implementation of BookDao
 */
public class JdbcBookDao implements BookDao {

    @Override
    public Book findById(Integer bookId) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractBookFromResultSet(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding book: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> findAll() throws DataAccessException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
            
            return books;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all books: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> findByTitle(String title) throws DataAccessException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + title + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
            
            return books;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding books by title: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> findByAuthor(String author) throws DataAccessException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE author LIKE ? ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + author + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
            
            return books;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding books by author: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Book> findByGenre(String genre) throws DataAccessException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE genre = ? ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, genre);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
            
            return books;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding books by genre: " + e.getMessage(), e);
        }
    }

    @Override
    public void create(Book book) throws DataAccessException {
        String sql = "INSERT INTO books (title, author, isbn, publisher, year_published, genre, availability_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getIsbn());
            stmt.setString(4, book.getPublisher());
            stmt.setObject(5, book.getYearPublished());
            stmt.setString(6, book.getGenre());
            stmt.setString(7, book.getAvailabilityStatus().name());
            
            stmt.executeUpdate();
            
            // Get the generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                book.setBookId(rs.getInt(1));
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error creating book: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Book book) throws DataAccessException {
        String sql = "UPDATE books SET title = ?, author = ?, isbn = ?, publisher = ?, " +
                     "year_published = ?, genre = ?, availability_status = ? WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getIsbn());
            stmt.setString(4, book.getPublisher());
            stmt.setObject(5, book.getYearPublished());
            stmt.setString(6, book.getGenre());
            stmt.setString(7, book.getAvailabilityStatus().name());
            stmt.setInt(8, book.getBookId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("Book not found: " + book.getBookId());
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error updating book: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer bookId) throws DataAccessException {
        String sql = "DELETE FROM books WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("Book not found: " + bookId);
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting book: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to extract Book object from ResultSet
     */
    private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(rs.getString("isbn"));
        book.setPublisher(rs.getString("publisher"));
        book.setYearPublished(rs.getObject("year_published", Integer.class));
        book.setGenre(rs.getString("genre"));
        book.setAvailabilityStatus(AvailabilityStatus.valueOf(rs.getString("availability_status")));
        return book;
    }
}
