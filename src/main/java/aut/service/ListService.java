package aut.service;

import aut.model.*;
import aut.repository.*;

import java.util.List;
import java.util.Objects;

/** Stories 4-6: create, view and delete lists. */
public class ListService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final OwnershipGuard guard;

    public ListService(ListRepository lists, TaskRepository tasks) {
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
        this.guard = new OwnershipGuard(lists, tasks);
    }

    public TodoList createList(long userId, String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || clean.length() > 40)
            throw new IllegalArgumentException("List name must contain 1 to 40 characters.");
        if (lists.existsByUserIdAndName(userId, clean))
            throw new IllegalArgumentException("You already have a list with this name.");
        return lists.save(new TodoList(lists.nextId(), userId, clean));
    }

    public List<ListSummary> getLists(long userId) {
        return lists.findByUserId(userId).stream()
                .map(l -> new ListSummary(l.getId(), l.getName(),
                        tasks.findByListId(l.getId()).stream().filter(t -> !t.isCompleted()).count()))
                .toList();
    }

    public void deleteList(long userId, long listId) {
        guard.ownedList(userId, listId);
        if (!tasks.findByListId(listId).isEmpty())
            throw new IllegalStateException("Only an empty list can be deleted; even completed tasks prevent deletion.");
        lists.deleteById(listId);
    }
}
