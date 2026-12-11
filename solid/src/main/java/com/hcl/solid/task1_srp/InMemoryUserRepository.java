package com.hcl.solid.task1_srp;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory UserRepository implementation for local lab execution and testing.
 */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> usersByEmail = new HashMap<>();

    @Override
    public void save(User user) {
        usersByEmail.put(user.getEmail().toLowerCase(), user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersByEmail.get(email.toLowerCase()));
    }
}
