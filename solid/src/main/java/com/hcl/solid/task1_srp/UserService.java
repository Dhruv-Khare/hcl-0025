package com.hcl.solid.task1_srp;

import java.util.Objects;

/**
 * Single Responsibility: orchestrates user registration by delegating validation,
 * persistence, and email delivery to dedicated collaborators.
 */
public class UserService {
    private final UserValidator validator;
    private final UserRepository repository;
    private final EmailService emailService;

    public UserService(UserValidator validator, UserRepository repository, EmailService emailService) {
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.emailService = Objects.requireNonNull(emailService, "emailService must not be null");
    }

    public User register(User user) {
        validator.validate(user);
        if (repository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalStateException("User already registered with email: " + user.getEmail());
        }
        repository.save(user);
        emailService.sendWelcomeEmail(user);
        return user;
    }
}
