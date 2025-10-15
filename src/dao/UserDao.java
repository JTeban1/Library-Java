package dao;

import java.util.List;

import model.User;
import util.exception.DataAccessException;

/**
 * DAO interface for user data access
 */
public interface UserDao {

    /**
     * Find a user by ID
     * @return User or null if not found
     * @throws DataAccessException if access fails
     */
    User findById(Integer userId) throws DataAccessException;

    /**
     * Find a user by username
     * @return User or null if not found
     * @throws DataAccessException if access fails
     */
    User findByUsername(String username) throws DataAccessException;

    /**
     * Find all users
     * @throws DataAccessException if access fails
     */
    List<User> findAll() throws DataAccessException;

    /**
     * Create a new user
     * @throws DataAccessException if access fails
     */
    void create(User user) throws DataAccessException;

    /**
     * Update an existing user
     * @throws DataAccessException if access fails
     */
    void update(User user) throws DataAccessException;

    /**
     * Delete a user
     * @throws DataAccessException if access fails
     */
    void delete(Integer userId) throws DataAccessException;
}
