package integration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.*;

import config.TestDatabaseConfig;
import controller.BookController;
import dao.BookDao;
import dao.impl.JdbcBookDao;
import model.AvailabilityStatus;
import model.Book;
import service.BookService;

/**
 * Integration tests for Book Management Flow
 * Tests: Controller → Service → DAO → Database (end-to-end)
 * 
 * Uses JUnit 5 and real test database
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookManagementIntegrationTest {
    
    private static BookDao bookDao;
    private static BookService bookService;
    private static BookController bookController;
    
    @BeforeAll
    public static void setupTestEnvironment() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("BOOK MANAGEMENT - INTEGRATION TESTS");
        System.out.println("=".repeat(50) + "\n");
        
        // Configure test database
        TestDatabaseConfig.useTestDatabase();
        TestDatabaseConfig.createTestDatabase();
        TestDatabaseConfig.setupSchema();
        
        // Initialize components (like App.java does)
        bookDao = new JdbcBookDao();
        bookService = new BookService(bookDao);
        bookController = new BookController(bookService);
        
        System.out.println("✓ Test environment ready\n");
    }
    
    @BeforeEach
    public void cleanDatabase() {
        TestDatabaseConfig.cleanDatabase();
    }
    
    // ===== TEST 1: Create Book Flow =====
    
    @Test
    @Order(1)
    @DisplayName("Test 1: Complete book creation flow")
    public void testCompleteBookCreationFlow() {
        System.out.println("TEST 1: Book Creation Flow");
        System.out.println("-".repeat(30));
        
        // ARRANGE
        Book newBook = new Book();
        newBook.setTitle("Clean Code");
        newBook.setAuthor("Robert C. Martin");
        newBook.setIsbn("978-0132350884");
        newBook.setPublisher("Prentice Hall");
        newBook.setYearPublished(2008);
        newBook.setGenre("Programming");
        
        System.out.println("Creating book:");
        System.out.println("  Title: " + newBook.getTitle());
        System.out.println("  Author: " + newBook.getAuthor());
        System.out.println("  ISBN: " + newBook.getIsbn());
        System.out.println("  Publisher: " + newBook.getPublisher());
        System.out.println("  Year: " + newBook.getYearPublished());
        System.out.println("  Genre: " + newBook.getGenre());
        System.out.println();
        
        // ACT - Execute the full flow through all layers
        System.out.println("Executing: bookController.createBook()...");
        boolean result = bookController.createBook(newBook);
        System.out.println("Creation result: " + result);
        System.out.println();
        
        // ASSERT - Verify the result
        assertTrue(result, "Book creation should succeed");
        System.out.println("✓ Book creation returned true");
        
        // Verify book was persisted to database
        System.out.println("\nVerifying persistence in database...");
        List<Book> allBooks = bookController.listAllBooks();
        System.out.println("Books in database: " + allBooks.size());
        
        assertEquals(1, allBooks.size(), "Should have exactly 1 book in database");
        System.out.println("✓ Found exactly 1 book");
        
        // Verify all book details
        Book savedBook = allBooks.get(0);
        System.out.println("\nVerifying saved book details:");
        System.out.println("  ID: " + savedBook.getBookId());
        System.out.println("  Title: " + savedBook.getTitle());
        System.out.println("  Author: " + savedBook.getAuthor());
        System.out.println("  ISBN: " + savedBook.getIsbn());
        System.out.println("  Publisher: " + savedBook.getPublisher());
        System.out.println("  Year: " + savedBook.getYearPublished());
        System.out.println("  Genre: " + savedBook.getGenre());
        System.out.println("  Status: " + savedBook.getAvailabilityStatus());
        
        assertNotNull(savedBook.getBookId(), "Book should have an auto-generated ID");
        assertEquals("Clean Code", savedBook.getTitle());
        assertEquals("Robert C. Martin", savedBook.getAuthor());
        assertEquals("978-0132350884", savedBook.getIsbn());
        assertEquals("Prentice Hall", savedBook.getPublisher());
        assertEquals(2008, savedBook.getYearPublished());
        assertEquals("Programming", savedBook.getGenre());
        assertEquals(AvailabilityStatus.AVAILABLE, savedBook.getAvailabilityStatus());
        
        System.out.println("\n✓ ALL ASSERTIONS PASSED!");
        System.out.println("✓ Book was successfully created and persisted");
        System.out.println("✓ All fields match expected values");
        System.out.println("✓ Integration test SUCCESSFUL\n");
    }
    
    @AfterAll
    public static void tearDown() {
        System.out.println("=".repeat(50));
        System.out.println("Tests Complete - Cleaning up");
        System.out.println("=".repeat(50) + "\n");
    }
}
