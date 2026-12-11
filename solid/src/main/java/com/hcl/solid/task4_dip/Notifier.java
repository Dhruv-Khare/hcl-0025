package com.hcl.solid.task4_dip;

/**
 * Abstraction for notification delivery (Dependency Inversion Principle).
 * Both high-level services and low-level channel implementations depend on this interface.
 */
public interface Notifier {
    void send(String recipient, String message);
}
