package aut.service;

import aut.model.User;
import aut.repository.UserRepository;

import java.util.Objects;

/** Stories 1-2: registration and login. */
public class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;

    public AuthService(UserRepository users, PasswordHasher hasher) {
        this.users = Objects.requireNonNull(users);
        this.hasher = Objects.requireNonNull(hasher);
    }

    public User register(String username, String password) {
        String name = clean(username);
        if (name.isEmpty()) throw new IllegalArgumentException("Username is required.");
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        if (users.findByUsername(name).isPresent())
            throw new IllegalArgumentException("Username already exists.");
        return users.save(new User(users.nextId(), name, hasher.hash(password)));
    }

    public User login(String username, String password) {
        return users.findByUsername(clean(username))
                .filter(u -> hasher.verify(password, u.getPasswordHash()))
                .orElseThrow(() -> new IllegalArgumentException("Incorrect username or password."));
    }

    private static String clean(String s) { return s == null ? "" : s.trim(); }
}
