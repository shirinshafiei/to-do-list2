package aut.repository;

import aut.model.User;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private long sequence = 1;

    public long nextId() {
        return sequence++;
    }

    private final Map<String, User> data = new HashMap<>();

    public Optional<User> findByUsername(String name) {
        return Optional.ofNullable(data.get(name.toLowerCase(Locale.ROOT)));
    }

    public User save(User u) {
        String k = u.getUsername().trim().toLowerCase(Locale.ROOT);
        if (data.containsKey(k)) throw new RepositoryException("Duplicate username");
        data.put(k, u);
        return u;
    }
}
