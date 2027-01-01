package aut.repository;

import aut.model.User;

import java.util.Optional;

/**
 * Storage of users. All methods throw {@link RepositoryException} when the data cannot be accessed.
 */
public interface UserRepository {
    /**
     * Returns an unused user id.
     */
    long nextId();

    /**
     * Finds by username, ignoring case. Empty means no such user.
     */
    Optional<User> findByUsername(String username);

    /**
     * Stores a new user. A duplicate username is a RepositoryException.
     */
    User save(User user);
}
