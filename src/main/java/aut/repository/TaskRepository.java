package aut.repository;

import aut.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Storage of tasks. All methods throw {@link RepositoryException} when the data cannot be accessed.
 */
public interface TaskRepository {
    /**
     * Returns an unused task id.
     */
    long nextId();

    /**
     * Empty means no task has this id.
     */
    Optional<Task> findById(long id);

    /**
     * Tasks of one list ordered by id; an empty result means the list is empty.
     */
    List<Task> findByListId(long listId);

    /**
     * Inserts or replaces the task with the same id and returns it.
     */
    Task save(Task task);

    /**
     * Removes the task; does nothing if the id is unknown.
     */
    void deleteById(long id);
}
