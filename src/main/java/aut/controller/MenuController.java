package aut.controller;

import aut.repository.RepositoryException;

import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

/** Routes menu choices and turns errors into messages. */
public class MenuController {
    private final AccountController account;
    private final ListController lists;
    private final TaskController tasks;
    private final Session session;
    private final Console console;

    public MenuController(AccountController account, ListController lists, TaskController tasks,
                          Session session, Console console) {
        this.account = account;
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.console = console;
    }

    public void run() {
        console.print("=== Daily To-Do Manager ===");
        boolean running = true;
        while (running) {
            try {
                running = session.isGuest() ? guestMenu() : userMenu();
            } catch (NoSuchElementException e) {
                console.print("مورد یافت نشد");
            } catch (DateTimeParseException e) {
                console.print("Error: Invalid date, use YYYY-MM-DD.");
            } catch (RepositoryException e) {
                console.print("Data access failed: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                console.print("Error: " + e.getMessage());
            }
        }
        console.print("Goodbye!");
    }

    private boolean guestMenu() {
        console.print("\n1 Register  2 Login  0 Exit");
        switch (console.read("Choice: ")) {
            case "1" -> account.register();
            case "2" -> account.login();
            case "0" -> { return false; }
            default -> console.print("Invalid choice.");
        }
        return true;
    }

    private boolean userMenu() {
        console.print("\nSigned in as " + session.username());
        console.print("1 Create list  2 View lists  3 Delete list  4 Add task  5 View tasks  6 Edit task  "
                + "7 Toggle task status  8 Delete task  9 Overdue tasks  10 Logout  0 Exit");
        switch (console.read("Choice: ")) {
            case "1" -> lists.create();
            case "2" -> lists.viewAll();
            case "3" -> lists.delete();
            case "4" -> tasks.add();
            case "5" -> tasks.viewList();
            case "6" -> tasks.edit();
            case "7" -> tasks.changeStatus();
            case "8" -> tasks.delete();
            case "9" -> tasks.viewOverdue();
            case "10" -> account.logout();
            case "0" -> { return false; }
            default -> console.print("Invalid choice.");
        }
        return true;
    }
}
