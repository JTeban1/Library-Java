package util.validation;

import model.Book;
import util.exception.BadRequestException;

/**
 * Validator for Book entity
 */
public class BookValidator {

    /**
     * Validates book data
     * @param book The book to validate
     * @throws BadRequestException if validation fails
     */
    public static void validate(Book book) {
        CommonValidator.validateNotNull(book, "Book data");
        CommonValidator.validateRequired(book.getTitle(), "Book title");
        CommonValidator.validateRequired(book.getAuthor(), "Book author");
        CommonValidator.validateRequired(book.getIsbn(), "Book ISBN");
    }
}
