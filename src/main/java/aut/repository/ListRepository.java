package aut.repository;

import aut.model.TodoList;

import java.util.List;
import java.util.Optional;

/**
 * Storage of to-do lists. All methods throw {@link RepositoryException} when the data cannot be accessed.
 */
public interface ListRepository {
    /**
     * Returns an unused list id.
     */
    long nextId();

    /**
     * Empty means no list has this id.
     */
    Optional<TodoList> findById(long id);

    /**
     * Lists of one user ordered by id; an empty result means the user has none.
     */
    List<TodoList> findByUserId(long userId);

    /**
     * True if this user already has a list with this name, ignoring case.
     */
    boolean existsByUserIdAndName(long userId, String name);

    /**
     * Inserts or replaces the list with the same id and returns it.
     */
    TodoList save(TodoList list);

    /**
     * Removes the list; does nothing if the id is unknown.
     */
    void deleteById(long id);
}
