package dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.LoanDao;
import model.Loan;
import model.LoanStatus;
import util.DatabaseConnection;
import util.exception.DataAccessException;

/**
 * JDBC implementation of LoanDao
 */
public class JdbcLoanDao implements LoanDao {

    @Override
    public Loan findById(Integer loanId) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE loan_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, loanId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractLoanFromResultSet(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding loan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> findAll() throws DataAccessException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans ORDER BY loan_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
            
            return loans;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all loans: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> findByUserId(Integer memberId) throws DataAccessException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE user_id = ? ORDER BY loan_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, memberId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
            
            return loans;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding loans by member: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> findByBookId(Integer bookId) throws DataAccessException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE book_id = ? ORDER BY loan_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
            
            return loans;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding loans by book: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> findActiveLoans() throws DataAccessException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE status = 'ACTIVE' ORDER BY loan_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
            
            return loans;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding active loans: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Loan> findOverdueLoans() throws DataAccessException {
        List<Loan> loans = new ArrayList<>();
        // Find loans that are active and past their due date
        String sql = "SELECT * FROM loans WHERE status = 'ACTIVE' AND due_date < CURDATE() " +
                     "UNION " +
                     "SELECT * FROM loans WHERE status = 'OVERDUE' " +
                     "ORDER BY loan_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
            
            return loans;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding overdue loans: " + e.getMessage(), e);
        }
    }

    @Override
    public void create(Loan loan) throws DataAccessException {
        String sql = "INSERT INTO loans (book_id, user_id, loan_date, due_date, return_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getUserId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));
            stmt.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            stmt.setString(6, loan.getStatus().name());
            
            stmt.executeUpdate();
            
            // Get the generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                loan.setLoanId(rs.getInt(1));
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error creating loan: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Loan loan) throws DataAccessException {
        String sql = "UPDATE loans SET book_id = ?, user_id = ?, loan_date = ?, " +
                     "due_date = ?, return_date = ?, status = ? WHERE loan_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getUserId());
            stmt.setDate(3, Date.valueOf(loan.getLoanDate()));
            stmt.setDate(4, Date.valueOf(loan.getDueDate()));
            stmt.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            stmt.setString(6, loan.getStatus().name());
            stmt.setInt(7, loan.getLoanId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("Loan not found: " + loan.getLoanId());
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error updating loan: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer loanId) throws DataAccessException {
        String sql = "DELETE FROM loans WHERE loan_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, loanId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("Loan not found: " + loanId);
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting loan: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to extract Loan object from ResultSet
     */
    private Loan extractLoanFromResultSet(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setLoanDate(rs.getDate("loan_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());
        
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            loan.setReturnDate(returnDate.toLocalDate());
        }
        
        loan.setStatus(LoanStatus.valueOf(rs.getString("status")));
        return loan;
    }
}
