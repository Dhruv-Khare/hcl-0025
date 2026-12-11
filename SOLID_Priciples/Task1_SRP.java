import java.util.ArrayList;
import java.util.List;

/**
 * Task 1: Single Responsibility Principle (SRP)
 *
 * Problem: A single UserService class was responsible for:
 *   1. Validating user input
 *   2. Saving the user to a database
 *   3. Sending a welcome email
 *
 * Fix: Split each responsibility into its own focused class.
 * UserService now only coordinates the registration workflow.
 */
class User {
    private final String name;
    private final String email;

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}

class UserValidator {
    public void validate(User user) {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be empty.");
        }
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email address: " + user.getEmail());
        }
    }
}

class UserRepository {
    private final List<User> database = new ArrayList<>();

    public void save(User user) {
        database.add(user);
        System.out.println("[Repository] Saved user: " + user.getName() + " (" + user.getEmail() + ")");
    }

    public List<User> findAll() {
        return new ArrayList<>(database);
    }
}

class EmailService {
    public void sendWelcomeEmail(User user) {
        System.out.println("[Email] Welcome email sent to " + user.getEmail());
    }
}

class UserService {
    private final UserValidator validator;
    private final UserRepository repository;
    private final EmailService emailService;

    public UserService(UserValidator validator, UserRepository repository, EmailService emailService) {
        this.validator = validator;
        this.repository = repository;
        this.emailService = emailService;
    }

    public void register(User user) {
        validator.validate(user);
        repository.save(user);
        emailService.sendWelcomeEmail(user);
    }
}

public class Task1_SRP {
    public static void main(String[] args) {
        UserValidator validator = new UserValidator();
        UserRepository repository = new UserRepository();
        EmailService emailService = new EmailService();

        UserService userService = new UserService(validator, repository, emailService);

        System.out.println("=== Valid User Registration ===");
        userService.register(new User("Aarav", "aarav@example.com"));

        System.out.println("\n=== Invalid User Registration ===");
        try {
            userService.register(new User("Riya", "invalid-email"));
        } catch (IllegalArgumentException ex) {
            System.out.println("[Validation Error] " + ex.getMessage());
        }
    }
}
