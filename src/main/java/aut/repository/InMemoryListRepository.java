package aut.repository;

import aut.model.TodoList;

import java.util.*;

public class InMemoryListRepository implements ListRepository {
    private long sequence = 1;

    public long nextId() {
        return sequence++;
    }

    private final Map<Long, TodoList> data = new HashMap<>();

    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<TodoList> findByUserId(long uid) {
        return data.values().stream().filter(x -> x.getUserId() == uid).sorted(Comparator.comparingLong(TodoList::getId)).toList();
    }

    public boolean existsByUserIdAndName(long uid, String n) {
        return data.values().stream().anyMatch(x -> x.getUserId() == uid && x.getName().equalsIgnoreCase(n));
    }

    public TodoList save(TodoList x) {
        data.put(x.getId(), x);
        return x;
    }

    public void deleteById(long id) {
        data.remove(id);
    }
}
