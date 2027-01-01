package aut.service;

import aut.model.*;
import aut.repository.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Stories 7-12: task use cases. */
public class TaskService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final OwnershipGuard guard;
    private final Clock clock;

    public TaskService(ListRepository lists, TaskRepository tasks, Clock clock) {
        this.lists = Objects.requireNonNull(lists);
        this.tasks = Objects.requireNonNull(tasks);
        this.clock = Objects.requireNonNull(clock);
        this.guard = new OwnershipGuard(lists, tasks);
    }

    public Task addTask(long userId, long listId, String title, Priority priority, LocalDate due) {
        guard.ownedList(userId, listId);
        String clean = validTitle(title);
        validDue(due);
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        return tasks.save(new Task(tasks.nextId(), listId, clean, priority, due));
    }

    public List<Task> getTasks(long userId, long listId) {
        guard.ownedList(userId, listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(long userId, long taskId) { return guard.ownedTask(userId, taskId); }

    /** A null title or priority keeps the old value; a null due date removes it. */
    public void editTask(long userId, long taskId, String title, Priority priority, LocalDate due) {
        Task task = guard.ownedTask(userId, taskId);
        if (task.isCompleted()) throw new IllegalStateException("Completed tasks cannot be edited.");
        String newTitle = title == null ? task.getTitle() : validTitle(title);
        Priority newPriority = priority == null ? task.getPriority() : priority;
        if (!Objects.equals(due, task.getDueDate())) validDue(due);
        task.update(newTitle, newPriority, due);
        tasks.save(task);
    }

    public void toggleTask(long userId, long taskId, boolean completed) {
        Task task = guard.ownedTask(userId, taskId);
        if (task.isCompleted() == completed) throw new IllegalStateException("Task already has that status.");
        task.setCompleted(completed);
        tasks.save(task);
    }

    public void deleteTask(long userId, long taskId) {
        guard.ownedTask(userId, taskId);
        tasks.deleteById(taskId);
    }

    public List<OverdueTask> overdue(long userId) {
        LocalDate today = LocalDate.now(clock);
        List<OverdueTask> result = new ArrayList<>();
        for (TodoList list : lists.findByUserId(userId))
            for (Task t : tasks.findByListId(list.getId()))
                if (!t.isCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(today))
                    result.add(new OverdueTask(t.getId(), t.getTitle(), t.getDueDate(), list.getName()));
        result.sort(Comparator.comparing(OverdueTask::dueDate).thenComparingLong(OverdueTask::id));
        return result;
    }

    private static String validTitle(String s) {
        String x = s == null ? "" : s.trim();
        if (x.isEmpty() || x.length() > 80)
            throw new IllegalArgumentException("Task title must contain 1 to 80 characters.");
        return x;
    }

    private void validDue(LocalDate d) {
        if (d != null && d.isBefore(LocalDate.now(clock)))
            throw new IllegalArgumentException("Due date must be today or later.");
    }
}
