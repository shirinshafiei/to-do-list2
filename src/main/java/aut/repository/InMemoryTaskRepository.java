package aut.repository;

import aut.model.Task;

import java.util.*;

public class InMemoryTaskRepository implements TaskRepository {
    private long sequence = 1;

    public long nextId() {
        return sequence++;
    }

    private final Map<Long, Task> data = new HashMap<>();

    public Optional<Task> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Task> findByListId(long id) {
        return data.values().stream().filter(x -> x.getListId() == id).sorted(Comparator.comparingLong(Task::getId)).toList();
    }

    public Task save(Task x) {
        data.put(x.getId(), x);
        return x;
    }

    public void deleteById(long id) {
        data.remove(id);
    }
}
