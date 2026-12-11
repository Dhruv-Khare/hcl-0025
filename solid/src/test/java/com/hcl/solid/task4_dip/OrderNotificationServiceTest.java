package com.hcl.solid.task4_dip;

import com.hcl.solid.Assertions;

/**
 * Unit tests for Task 4 (DIP) using FakeNotifier injected via constructor.
 */
public class OrderNotificationServiceTest {
    public static void runAll() {
        testSendsConfirmationViaInjectedFakeNotifier();
        testRejectsBlankRecipientOrOrderId();
        testSupportsNewChannelWithoutModifyingService();
    }

    private static void testSendsConfirmationViaInjectedFakeNotifier() {
        FakeNotifier fakeNotifier = new FakeNotifier();
        OrderNotificationService service = new OrderNotificationService(fakeNotifier);

        service.notifyOrderConfirmed("buyer@example.com", "ORD-500");

        Assertions.assertEquals(1, fakeNotifier.getCount(), "Expected 1 notification");
        FakeNotifier.SentNotification record = fakeNotifier.getSentNotifications().get(0);
        Assertions.assertEquals("buyer@example.com", record.getRecipient(), "Recipient mismatch");
        Assertions.assertEquals("Order ORD-500 has been confirmed.", record.getMessage(), "Message mismatch");
    }

    private static void testRejectsBlankRecipientOrOrderId() {
        FakeNotifier fakeNotifier = new FakeNotifier();
        OrderNotificationService service = new OrderNotificationService(fakeNotifier);

        Assertions.assertThrows(IllegalArgumentException.class, new Runnable() {
            @Override
            public void run() {
                service.notifyOrderConfirmed("   ", "ORD-500");
            }
        }, "Blank recipient should fail");

        Assertions.assertThrows(IllegalArgumentException.class, new Runnable() {
            @Override
            public void run() {
                service.notifyOrderConfirmed("buyer@example.com", "");
            }
        }, "Blank orderId should fail");

        Assertions.assertEquals(0, fakeNotifier.getCount(), "No notification should be sent on invalid input");
    }

    private static void testSupportsNewChannelWithoutModifyingService() {
        final StringBuilder captured = new StringBuilder();
        Notifier slackChannel = new Notifier() {
            @Override
            public void send(String recipient, String message) {
                captured.append(recipient).append(":").append(message);
            }
        };

        OrderNotificationService service = new OrderNotificationService(slackChannel);
        service.notifyOrderConfirmed("#orders", "ORD-777");

        Assertions.assertEquals("#orders:Order ORD-777 has been confirmed.", captured.toString(),
                "Custom Notifier channel should work without editing OrderNotificationService");
    }
}
