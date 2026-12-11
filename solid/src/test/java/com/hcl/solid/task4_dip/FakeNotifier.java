package com.hcl.solid.task4_dip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fake Notifier for unit testing OrderNotificationService without external I/O.
 */
public class FakeNotifier implements Notifier {
    public static final class SentNotification {
        private final String recipient;
        private final String message;

        public SentNotification(String recipient, String message) {
            this.recipient = recipient;
            this.message = message;
        }

        public String getRecipient() {
            return recipient;
        }

        public String getMessage() {
            return message;
        }
    }

    private final List<SentNotification> sent = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sent.add(new SentNotification(recipient, message));
    }

    public List<SentNotification> getSentNotifications() {
        return Collections.unmodifiableList(sent);
    }

    public int getCount() {
        return sent.size();
    }
}
