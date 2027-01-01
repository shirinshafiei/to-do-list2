package aut;

import aut.controller.*;
import aut.repository.*;
import aut.service.*;

import java.time.Clock;

public class App {
    public static void main(String[] args) {
        ListRepository listRepo = new InMemoryListRepository();
        TaskRepository taskRepo = new InMemoryTaskRepository();
        Session session = new Session();
        Console console = new Console();
        new MenuController(
                new AccountController(new AuthService(new InMemoryUserRepository(), new Pbkdf2PasswordHasher()), session, console),
                new ListController(new ListService(listRepo, taskRepo), session, console),
                new TaskController(new TaskService(listRepo, taskRepo, Clock.systemDefaultZone()), session, console),
                session, console).run();
    }
}
