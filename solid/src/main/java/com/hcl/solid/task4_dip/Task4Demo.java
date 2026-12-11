package com.hcl.solid.task4_dip;

/**
 * Demonstrates Task 4 (DIP): injecting different Notifier channels via constructor
 * without editing OrderNotificationService.
 */
public class Task4Demo {
    public static void main(String[] args) {
        System.out.println("=== Task 4: Dependency Inversion Principle (DIP) ===");

        OrderNotificationService emailService = new OrderNotificationService(new EmailNotifier());
        emailService.notifyOrderConfirmed("alice@example.com", "ORD-101");

        OrderNotificationService smsService = new OrderNotificationService(new SmsNotifier());
        smsService.notifyOrderConfirmed("+91-9876543210", "ORD-102");

        OrderNotificationService pushService = new OrderNotificationService(new PushNotifier());
        pushService.notifyOrderConfirmed("device-token-42", "ORD-103");
    }
}
