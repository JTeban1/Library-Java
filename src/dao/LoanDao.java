package dao;

import java.util.List;

import model.Loan;
import util.exception.DataAccessException;

/**
 * DAO interface for loan data access
 */
public interface LoanDao {

    /**
     * Find a loan by ID
     * @return Loan or null if not found
     * @throws DataAccessException if access fails
     */
    Loan findById(Integer loanId) throws DataAccessException;

    /**
     * Find all loans
     * @throws DataAccessException if access fails
     */
    List<Loan> findAll() throws DataAccessException;

    /**
     * Find loans by user
     * @throws DataAccessException if access fails
     */
    List<Loan> findByUserId(Integer userId) throws DataAccessException;

    /**
     * Find loans by book
     * @throws DataAccessException if access fails
     */
    List<Loan> findByBookId(Integer bookId) throws DataAccessException;

    /**
     * Find active loans
     * @throws DataAccessException if access fails
     */
    List<Loan> findActiveLoans() throws DataAccessException;

    /**
     * Find overdue loans
     * @throws DataAccessException if access fails
     */
    List<Loan> findOverdueLoans() throws DataAccessException;

    /**
     * Create a new loan
     * @throws DataAccessException if access fails
     */
    void create(Loan loan) throws DataAccessException;

    /**
     * Update an existing loan
     * @throws DataAccessException if access fails
     */
    void update(Loan loan) throws DataAccessException;

    /**
     * Delete a loan
     * @throws DataAccessException if access fails
     */
    void delete(Integer loanId) throws DataAccessException;
}
