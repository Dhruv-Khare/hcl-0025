import java.util.ArrayList;
import java.util.List;

/**
 * Task 4: Dependency Inversion Principle (DIP)
 *
 * Problem: High-level OrderService directly instantiating an EmailNotifier
 * makes it tightly coupled and hard to test without sending real notifications.
 *
 * Fix: Depend on a Notifier abstraction, inject it via the constructor,
 * and test OrderService using a FakeNotifier.
 */
interface Notifier {
    void send(String recipient, String message);
}

class EmailNotifier implements Notifier {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[EmailNotifier] To: " + recipient + " | Message: " + message);
    }
}

class OrderService {
    private final Notifier notifier;

    public OrderService(Notifier notifier) {
        this.notifier = notifier;
    }

    public void placeOrder(String orderId, String customerEmail) {
        // Core order placement logic would go here
        notifier.send(customerEmail, "Order " + orderId + " confirmed!");
    }
}

class FakeNotifier implements Notifier {
    static class SentNotification {
        final String recipient;
        final String message;

        SentNotification(String recipient, String message) {
            this.recipient = recipient;
            this.message = message;
        }
    }

    private final List<SentNotification> sent = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sent.add(new SentNotification(recipient, message));
    }

    public List<SentNotification> getSentNotifications() {
        return sent;
    }
}

public class Task4_DIP {
    public static void main(String[] args) {
        System.out.println("=== Production Usage (EmailNotifier) ===");
        OrderService prodService = new OrderService(new EmailNotifier());
        prodService.placeOrder("ORD-101", "customer@example.com");

        System.out.println("\n=== Unit Test with FakeNotifier ===");
        FakeNotifier fakeNotifier = new FakeNotifier();
        OrderService testService = new OrderService(fakeNotifier);

        testService.placeOrder("ORD-999", "test@example.com");

        List<FakeNotifier.SentNotification> notifications = fakeNotifier.getSentNotifications();
        if (notifications.size() != 1) {
            throw new AssertionError("Expected 1 notification, got " + notifications.size());
        }
        FakeNotifier.SentNotification first = notifications.get(0);
        if (!"test@example.com".equals(first.recipient)) {
            throw new AssertionError("Unexpected recipient: " + first.recipient);
        }
        if (!"Order ORD-999 confirmed!".equals(first.message)) {
            throw new AssertionError("Unexpected message: " + first.message);
        }

        System.out.println("Test passed! Captured notification -> To: "
                + first.recipient + ", Message: " + first.message);
    }
}
