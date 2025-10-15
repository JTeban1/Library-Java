package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.UserDao;
import model.User;
import model.UserRole;
import util.DatabaseConnection;
import util.exception.DataAccessException;

/**
 * JDBC implementation of UserDao
 */
public class JdbcUserDao implements UserDao {

    @Override
    public User findById(Integer userId) throws DataAccessException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding user: " + e.getMessage(), e);
        }
    }

    @Override
    public User findByUsername(String username) throws DataAccessException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
            
            return null;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding user by username: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() throws DataAccessException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
            return users;
            
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all users: " + e.getMessage(), e);
        }
    }

    @Override
    public void create(User user) throws DataAccessException {
        String sql = "INSERT INTO users (username, password, full_name, email, status, role) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getStatus());
            stmt.setString(6, user.getRole().name());
            
            stmt.executeUpdate();
            
            // Get the generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                user.setUserId(rs.getInt(1));
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error creating user: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(User user) throws DataAccessException {
        String sql = "UPDATE users SET username = ?, password = ?, full_name = ?, email = ?, status = ?, role = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getStatus());
            stmt.setString(6, user.getRole().name());
            stmt.setInt(7, user.getUserId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("User not found: " + user.getUserId());
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error updating user: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer userId) throws DataAccessException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DataAccessException("User not found: " + userId);
            }
            
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting user: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to extract User object from ResultSet
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setStatus(rs.getString("status"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        return user;
    }
}
