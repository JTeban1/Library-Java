package util.validation;

import model.Loan;
import util.exception.BadRequestException;

/**
 * Validator for Loan entity
 */
public class LoanValidator {

    /**
     * Validates loan data
     * @param loan The loan to validate
     * @throws BadRequestException if validation fails
     */
    public static void validate(Loan loan) {
        CommonValidator.validateNotNull(loan, "Loan data");
        CommonValidator.validateNotNull(loan.getBookId(), "Book ID");
        CommonValidator.validateNotNull(loan.getUserId(), "User ID");
    }
}
