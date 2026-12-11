package com.hcl.solid.task4_dip;

import java.util.Objects;

/**
 * High-level business service that depends on the Notifier abstraction via constructor injection
 * rather than concrete notification channels (Dependency Inversion Principle).
 */
public class OrderNotificationService {
    private final Notifier notifier;

    public OrderNotificationService(Notifier notifier) {
        this.notifier = Objects.requireNonNull(notifier, "notifier must not be null");
    }

    public void notifyOrderConfirmed(String recipient, String orderId) {
        if (recipient == null || recipient.trim().isEmpty()) {
            throw new IllegalArgumentException("recipient must not be blank");
        }
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        notifier.send(recipient, "Order " + orderId + " has been confirmed.");
    }
}
