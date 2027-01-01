package aut.controller;

import aut.service.AuthService;

/** Stories 1-3. */
public class AccountController {
    private final AuthService auth;
    private final Session session;
    private final Console console;

    public AccountController(AuthService auth, Session session, Console console) {
        this.auth = auth;
        this.session = session;
        this.console = console;
    }

    public void register() {
        String username = console.read("Username: ");
        String password = console.readRaw("Password (at least 8 characters): ");
        auth.register(username, password);
        console.print("Account created. Please log in.");
    }

    public void login() {
        String username = console.read("Username: ");
        session.signIn(auth.login(username, console.readRaw("Password: ")));
        console.print("Welcome, " + session.username() + "!");
    }

    public void logout() {
        session.signOut();
        console.print("Logged out.");
    }
}
