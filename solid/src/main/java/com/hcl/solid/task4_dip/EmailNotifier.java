package com.hcl.solid.task4_dip;

/**
 * Low-level email notification channel implementing Notifier.
 */
public class EmailNotifier implements Notifier {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[EmailNotifier] To: " + recipient + " | Message: " + message);
    }
}
