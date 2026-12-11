package com.hcl.solid.task2_ocp;

/**
 * Abstraction for shipping cost calculation rules (Open/Closed Principle).
 * New shipping rules implement this interface without modifying ShippingCostCalculator.
 */
public interface ShippingRule {
    String getName();

    double calculateCost(ShippingOrder order);
}
