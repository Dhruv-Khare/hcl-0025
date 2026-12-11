package com.hcl.solid.task4_dip;

/**
 * Additional notification channel added without modifying OrderNotificationService.
 */
public class PushNotifier implements Notifier {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[PushNotifier] Device/User: " + recipient + " | Message: " + message);
    }
}
