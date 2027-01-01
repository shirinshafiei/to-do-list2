package aut.service;

import aut.model.*;

import java.time.LocalDate;
import java.util.*;

public class AppService {
    private final Map<Long, User> users = new HashMap<>();
    private final Map<String, User> usernames = new HashMap<>();
    private final Map<Long, TodoList> lists = new HashMap<>();
    private final Map<Long, Task> tasks = new HashMap<>();
    private long userSeq = 1, listSeq = 1, taskSeq = 1;
    private final java.time.Clock clock;

    public AppService() {
        this(java.time.Clock.systemDefaultZone());
    }

    public AppService(java.time.Clock clock) {
        this.clock = clock;
    }

    public User register(String username, String password) {
        String u = clean(username);
        if (u.isEmpty()) throw new IllegalArgumentException("Username is required.");
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        String key = u.toLowerCase(Locale.ROOT);
        if (usernames.containsKey(key)) throw new IllegalArgumentException("Username already exists.");
        User x = new User(userSeq++, u, PasswordUtil.hash(password));
        users.put(x.getId(), x);
        usernames.put(key, x);
        return x;
    }

    public User login(String username, String password) {
        User u = usernames.get(clean(username).toLowerCase(Locale.ROOT));
        if (u == null || !PasswordUtil.verify(password, u.getPasswordHash()))
            throw new IllegalArgumentException("Incorrect username or password.");
        return u;
    }

    public TodoList createList(long uid, String name) {
        name = clean(name);
        if (name.length() < 1 || name.length() > 40)
            throw new IllegalArgumentException("List name must contain 1 to 40 characters.");
        for (TodoList l : lists.values())
            if (l.getUserId() == uid && l.getName().equalsIgnoreCase(name))
                throw new IllegalArgumentException("You already have a list with this name.");
        TodoList l = new TodoList(listSeq++, uid, name);
        lists.put(l.getId(), l);
        return l;
    }

    public List<TodoList> getLists(long uid) {
        return lists.values().stream().filter(l -> l.getUserId() == uid).sorted(Comparator.comparingLong(TodoList::getId)).toList();
    }

    public long remaining(long listId, long uid) {
        ownedList(listId, uid);
        return tasks.values().stream().filter(t -> t.getListId() == listId && !t.isCompleted()).count();
    }

    public void deleteList(long id, long uid) {
        ownedList(id, uid);
        if (tasks.values().stream().anyMatch(t -> t.getListId() == id))
            throw new IllegalStateException("Only an empty list can be deleted; even completed tasks prevent deletion.");
        lists.remove(id);
    }

    public Task addTask(long uid, long listId, String title, Priority priority, LocalDate due) {
        ownedList(listId, uid);
        title = validTitle(title);
        validDue(due);
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        Task t = new Task(taskSeq++, listId, title, priority, due);
        tasks.put(t.getId(), t);
        return t;
    }

    public List<Task> getTasks(long uid, long listId) {
        ownedList(listId, uid);
        return tasks.values().stream().filter(t -> t.getListId() == listId).sorted(Comparator.comparingLong(Task::getId)).toList();
    }

    public Task getTask(long uid, long id) {
        return ownedTask(id, uid);
    }

    public void editTask(long uid, long id, String title, Priority priority, LocalDate due) {
        Task t = ownedTask(id, uid);
        if (t.isCompleted()) throw new IllegalStateException("Completed tasks cannot be edited.");
        String nt = title == null ? t.getTitle() : validTitle(title);
        Priority np = priority == null ? t.getPriority() : priority;
        LocalDate nd = due;
        if (!Objects.equals(nd, t.getDueDate())) validDue(nd);
        t.update(nt, np, nd);
    }

    public void toggleTask(long uid, long id, boolean completed) {
        Task t = ownedTask(id, uid);
        if (t.isCompleted() == completed) throw new IllegalStateException("Task already has that status.");
        t.setCompleted(completed);
    }

    public void deleteTask(long uid, long id) {
        ownedTask(id, uid);
        tasks.remove(id);
    }

    public List<String> overdue(long uid) {
        List<String> out = new ArrayList<>();
        tasks.values().stream().filter(t -> !t.isCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now(clock)) && ownedList(t.getListId(), uid) != null).sorted(Comparator.comparing(Task::getDueDate).thenComparingLong(Task::getId)).forEach(t -> out.add("#" + t.getId() + " | " + t.getTitle() + " | " + t.getDueDate() + " | " + listName(t.getListId())));
        return out;
    }

    public String listName(long id) {
        TodoList l = lists.get(id);
        return l == null ? "(unknown list)" : l.getName();
    }

    private TodoList ownedList(long id, long uid) {
        TodoList l = lists.get(id);
        if (l == null || l.getUserId() != uid) throw new NoSuchElementException("Not found.");
        return l;
    }

    private Task ownedTask(long id, long uid) {
        Task t = tasks.get(id);
        if (t == null || ownedList(t.getListId(), uid) == null) throw new NoSuchElementException("Not found.");
        return t;
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String validTitle(String s) {
        String x = clean(s);
        if (x.length() < 1 || x.length() > 80)
            throw new IllegalArgumentException("Task title must contain 1 to 80 characters.");
        return x;
    }

    private void validDue(LocalDate d) {
        if (d != null && d.isBefore(LocalDate.now(clock)))
            throw new IllegalArgumentException("Due date must be today or later.");
    }
}
