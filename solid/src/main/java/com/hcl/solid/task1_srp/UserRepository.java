package com.hcl.solid.task1_srp;

import java.util.Optional;

/**
 * Single Responsibility: persists and retrieves User entities.
 */
public interface UserRepository {
    void save(User user);

    Optional<User> findByEmail(String email);
}
