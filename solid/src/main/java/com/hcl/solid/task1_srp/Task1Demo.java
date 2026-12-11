package com.hcl.solid.task1_srp;

/**
 * Demonstrates Task 1 (SRP): UserService split into UserValidator, UserRepository, and EmailService.
 */
public class Task1Demo {
    public static void main(String[] args) {
        System.out.println("=== Task 1: Single Responsibility Principle (SRP) ===");
        UserService userService = new UserService(
                new UserValidator(),
                new InMemoryUserRepository(),
                new ConsoleEmailService()
        );

        User alice = new User("u-1", "Alice Sharma", "alice@example.com");
        userService.register(alice);
        System.out.println("Registered: " + alice);

        try {
            userService.register(new User("u-2", "Bob", "not-an-email"));
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation rejected invalid user: " + ex.getMessage());
        }
    }
}
