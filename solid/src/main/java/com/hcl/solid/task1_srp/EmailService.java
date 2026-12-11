package com.hcl.solid.task1_srp;

/**
 * Single Responsibility: sends email messages.
 */
public interface EmailService {
    void sendWelcomeEmail(User user);
}
