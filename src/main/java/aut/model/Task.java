package aut.model;

import java.time.LocalDate;

public class Task {
    private final long id, listId;
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;

    public Task(long id, long listId, String title, Priority priority, LocalDate dueDate) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void update(String title, Priority priority, LocalDate dueDate) {
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
