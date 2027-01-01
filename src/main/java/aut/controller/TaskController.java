package aut.controller;

import aut.model.*;
import aut.service.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Stories 7-12: parses input, calls TaskService, formats the result. */
public class TaskController {
    private final TaskService tasks;
    private final Session session;
    private final Console console;

    public TaskController(TaskService tasks, Session session, Console console) {
        this.tasks = tasks;
        this.session = session;
        this.console = console;
    }

    public void add() {
        long listId = console.readId("List ID: ");
        String title = console.read("Title: ");
        Priority priority = parsePriority(console.read("Priority LOW/MEDIUM/HIGH: "));
        String due = console.read("Due date YYYY-MM-DD (blank for none): ");
        Task task = tasks.addTask(session.userId(), listId, title, priority,
                due.isEmpty() ? null : LocalDate.parse(due));
        console.print("Task created #" + task.getId());
    }

    public void viewList() {
        List<Task> all = tasks.getTasks(session.userId(), console.readId("List ID: "));
        if (all.isEmpty()) console.print("This list is empty.");
        for (Task t : all) console.print(format(t));
    }

    public void edit() {
        long id = console.readId("Task ID: ");
        Task old = tasks.getTask(session.userId(), id);
        String title = console.read("New title (blank keeps current): ");
        String p = console.read("New priority LOW/MEDIUM/HIGH (blank keeps current): ");
        Priority priority = p.isEmpty() ? null : parsePriority(p);
        String d = console.read("New due date YYYY-MM-DD, '-' removes it, blank keeps it: ");
        LocalDate due = d.isEmpty() ? old.getDueDate() : d.equals("-") ? null : LocalDate.parse(d);
        tasks.editTask(session.userId(), id, title.isEmpty() ? null : title, priority, due);
        console.print("Task updated.");
    }

    public void changeStatus() {
        long id = console.readId("Task ID: ");
        String answer = console.read("Mark as done? (y/n): ");
        if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("n"))
            throw new IllegalArgumentException("Please answer y or n.");
        tasks.toggleTask(session.userId(), id, answer.equalsIgnoreCase("y"));
        console.print("Status updated.");
    }

    public void delete() {
        long id = console.readId("Task ID: ");
        tasks.getTask(session.userId(), id);
        if (console.read("Confirm deletion? (y/n): ").equalsIgnoreCase("y")) {
            tasks.deleteTask(session.userId(), id);
            console.print("Task deleted.");
        } else console.print("Cancelled; task remains.");
    }

    public void viewOverdue() {
        List<OverdueTask> all = tasks.overdue(session.userId());
        if (all.isEmpty()) console.print("No overdue tasks.");
        for (OverdueTask t : all)
            console.print("#" + t.id() + " | " + t.title() + " | " + t.dueDate() + " | " + t.listName());
    }

    private static Priority parsePriority(String s) {
        try {
            return Priority.valueOf(s.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM or HIGH.");
        }
    }

    private static String format(Task t) {
        return "#" + t.getId() + " | " + t.getTitle() + " | " + t.getPriority() + " | "
                + (t.getDueDate() == null ? "بدون مهلت" : t.getDueDate()) + " | "
                + (t.isCompleted() ? "DONE" : "TODO");
    }
}
