package aut.ui;

import aut.model.*;
import aut.service.AppService;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleUI {
    private final AppService service;
    private final Scanner in = new Scanner(System.in);
    private User current;

    public ConsoleUI(AppService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== Daily To-Do Manager ===");
        boolean running = true;
        while (running) {
            try {
                if (current == null) running = guestMenu();
                else running = userMenu();
            } catch (NoSuchElementException e) {
                System.out.println("مورد یافت نشد");
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Error: Invalid date, use YYYY-MM-DD.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private boolean guestMenu() {
        System.out.println("\n1 Register  2 Login  0 Exit");
        String c = ask("Choice: ");
        switch (c) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid choice.");
        }
        return true;
    }

    private boolean userMenu() {
        System.out.println("\nSigned in as " + current.getUsername());
        System.out.println("1 Create list  2 View lists  3 Delete list  4 Add task  5 View tasks  6 Edit task  7 Toggle task status  8 Delete task  9 Overdue tasks  10 Logout  0 Exit");
        String c = ask("Choice: ");
        switch (c) {
            case "1" -> createList();
            case "2" -> viewLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> viewTasks();
            case "6" -> editTask();
            case "7" -> toggle();
            case "8" -> deleteTask();
            case "9" -> overdue();
            case "10" -> {
                current = null;
                System.out.println("Logged out.");
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid choice.");
        }
        return true;
    }

    private void register() {
        String u = ask("Username: ");
        String p = raw("Password (at least 8 characters): ");
        service.register(u, p);
        System.out.println("Account created. Please log in.");
    }

    private void login() {
        current = service.login(ask("Username: "), raw("Password: "));
        System.out.println("Welcome, " + current.getUsername() + "!");
    }

    private void createList() {
        TodoList l = service.createList(current.getId(), ask("List name: "));
        System.out.println("Created list #" + l.getId());
    }

    private void viewLists() {
        List<TodoList> ls = service.getLists(current.getId());
        if (ls.isEmpty()) {
            System.out.println("You have no lists.");
            return;
        }
        for (TodoList l : ls)
            System.out.println("#" + l.getId() + " | " + l.getName() + " | remaining: " + service.remaining(l.getId(), current.getId()));
    }

    private void deleteList() {
        long id = number("List ID: ");
        service.deleteList(id, current.getId());
        System.out.println("List deleted.");
    }

    private void addTask() {
        long id = number("List ID: ");
        String title = ask("Title: ");
        Priority p = priority();
        LocalDate d = date("Due date YYYY-MM-DD (blank for none): ", true);
        Task t = service.addTask(current.getId(), id, title, p, d);
        System.out.println("Task created #" + t.getId());
    }

    private void viewTasks() {
        long id = number("List ID: ");
        List<Task> ts = service.getTasks(current.getId(), id);
        if (ts.isEmpty()) {
            System.out.println("This list is empty.");
            return;
        }
        for (Task t : ts) System.out.println(format(t));
    }

    private void editTask() {
        long id = number("Task ID: ");
        Task old = service.getTask(current.getId(), id);
        String title = ask("New title (blank keeps current): ");
        Priority p = null;
        String ps = ask("New priority LOW/MEDIUM/HIGH (blank keeps current): ");
        if (!ps.isBlank()) p = Priority.from(ps);
        String ds = ask("New due date YYYY-MM-DD, '-' removes it, blank keeps it: ");
        LocalDate d = ds.isBlank() ? old.getDueDate() : (ds.equals("-") ? null : LocalDate.parse(ds));
        service.editTask(current.getId(), id, title.isBlank() ? null : title, p, d);
        System.out.println("Task updated.");
    }

    private void toggle() {
        long id = number("Task ID: ");
        String s = ask("Mark as done? (y/n): ");
        if (!s.equalsIgnoreCase("y") && !s.equalsIgnoreCase("n"))
            throw new IllegalArgumentException("Please answer y or n.");
        service.toggleTask(current.getId(), id, s.equalsIgnoreCase("y"));
        System.out.println("Status updated.");
    }

    private void deleteTask() {
        long id = number("Task ID: ");
        service.getTask(current.getId(), id);
        if (ask("Confirm deletion? (y/n): ").equalsIgnoreCase("y")) {
            service.deleteTask(current.getId(), id);
            System.out.println("Task deleted.");
        } else System.out.println("Cancelled; task remains.");
    }

    private void overdue() {
        List<String> xs = service.overdue(current.getId());
        if (xs.isEmpty()) System.out.println("No overdue tasks.");
        else xs.forEach(System.out::println);
    }

    private Priority priority() {
        return Priority.from(ask("Priority LOW/MEDIUM/HIGH: "));
    }

    private LocalDate date(String prompt, boolean optional) {
        String s = ask(prompt);
        return s.isBlank() && optional ? null : LocalDate.parse(s);
    }

    private long number(String p) {
        return Long.parseLong(ask(p));
    }

    private String ask(String p) {
        return raw(p).trim();
    }

    private String raw(String p) {
        System.out.print(p);
        return in.nextLine();
    }

    private String format(Task t) {
        return "#" + t.getId() + " | " + t.getTitle() + " | " + t.getPriority() + " | " + (t.getDueDate() == null ? "بدون مهلت" : t.getDueDate()) + " | " + (t.isCompleted() ? "DONE" : "TODO");
    }
}
