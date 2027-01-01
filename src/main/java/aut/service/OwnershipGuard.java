package aut.service;

import aut.model.*;
import aut.repository.*;

import java.util.NoSuchElementException;

/**
 * Shared rule of stories 4-12: a user reaches only their own data.
 */
public class OwnershipGuard {
    private final ListRepository lists;
    private final TaskRepository tasks;

    public OwnershipGuard(ListRepository lists, TaskRepository tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }

    public TodoList ownedList(long userId, long listId) {
        return lists.findById(listId)
                .filter(l -> l.getUserId() == userId)
                .orElseThrow(() -> new NoSuchElementException("Not found."));
    }

    public Task ownedTask(long userId, long taskId) {
        Task task = tasks.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Not found."));
        ownedList(userId, task.getListId());
        return task;
    }
}
