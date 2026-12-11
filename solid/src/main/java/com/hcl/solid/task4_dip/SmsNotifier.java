package com.hcl.solid.task4_dip;

/**
 * Low-level SMS notification channel implementing Notifier.
 */
public class SmsNotifier implements Notifier {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[SmsNotifier] To: " + recipient + " | Message: " + message);
    }
}
