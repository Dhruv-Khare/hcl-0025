package com.hcl.solid.task1_srp;

import com.hcl.solid.Assertions;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for Task 1 (SRP): UserValidator, UserRepository, EmailService, and UserService.
 */
public class UserServiceTest {
    public static void runAll() {
        testRegisterValidUserSavesAndSendsEmail();
        testInvalidEmailDoesNotSaveOrSendEmail();
        testDuplicateEmailIsRejected();
    }

    private static void testRegisterValidUserSavesAndSendsEmail() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        final List<User> emailedUsers = new ArrayList<>();
        EmailService spyEmail = new EmailService() {
            @Override
            public void sendWelcomeEmail(User user) {
                emailedUsers.add(user);
            }
        };

        UserService service = new UserService(new UserValidator(), repository, spyEmail);
        User user = new User("1", "Priya", "priya@example.com");

        service.register(user);

        Assertions.assertTrue(repository.findByEmail("priya@example.com").isPresent(),
                "Registered user should be saved in repository");
        Assertions.assertEquals(1, emailedUsers.size(), "Welcome email should be sent once");
        Assertions.assertEquals("priya@example.com", emailedUsers.get(0).getEmail(),
                "Welcome email should target registered user");
    }

    private static void testInvalidEmailDoesNotSaveOrSendEmail() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        final List<User> emailedUsers = new ArrayList<>();
        EmailService spyEmail = new EmailService() {
            @Override
            public void sendWelcomeEmail(User user) {
                emailedUsers.add(user);
            }
        };

        UserService service = new UserService(new UserValidator(), repository, spyEmail);
        Assertions.assertThrows(IllegalArgumentException.class, new Runnable() {
            @Override
            public void run() {
                service.register(new User("2", "Bad User", "invalid-email"));
            }
        }, "Invalid email should be rejected");

        Assertions.assertTrue(!repository.findByEmail("invalid-email").isPresent(),
                "Invalid user must not be persisted");
        Assertions.assertEquals(0, emailedUsers.size(), "No email should be sent for invalid user");
    }

    private static void testDuplicateEmailIsRejected() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        EmailService noOpEmail = new EmailService() {
            @Override
            public void sendWelcomeEmail(User user) {
            }
        };
        UserService service = new UserService(new UserValidator(), repository, noOpEmail);

        service.register(new User("1", "Priya", "priya@example.com"));
        Assertions.assertThrows(IllegalStateException.class, new Runnable() {
            @Override
            public void run() {
                service.register(new User("2", "Priya 2", "PRIYA@example.com"));
            }
        }, "Duplicate email should throw IllegalStateException");
    }
}
