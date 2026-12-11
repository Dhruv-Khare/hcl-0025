package com.hcl.solid.task1_srp;

/**
 * Console-backed EmailService implementation for demonstration.
 */
public class ConsoleEmailService implements EmailService {
    @Override
    public void sendWelcomeEmail(User user) {
        System.out.println("[EmailService] Welcome email sent to " + user.getEmail()
                + " for user " + user.getName());
    }
}
