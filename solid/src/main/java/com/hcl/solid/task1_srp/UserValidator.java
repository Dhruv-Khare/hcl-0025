package com.hcl.solid.task1_srp;

import java.util.regex.Pattern;

/**
 * Single Responsibility: validates user data before persistence or notification.
 */
public class UserValidator {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public void validate(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        if (user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("User name must not be blank");
        }
        if (!EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + user.getEmail());
        }
    }
}
