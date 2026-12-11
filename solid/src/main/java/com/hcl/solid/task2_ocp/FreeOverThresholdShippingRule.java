package com.hcl.solid.task2_ocp;

import java.util.Objects;

/**
 * Extension rule added without editing ShippingCostCalculator or existing rules:
 * waives shipping when orderTotal meets or exceeds the threshold.
 */
public class FreeOverThresholdShippingRule implements ShippingRule {
    private final double threshold;
    private final ShippingRule fallbackRule;

    public FreeOverThresholdShippingRule(double threshold, ShippingRule fallbackRule) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold must be non-negative");
        }
        this.threshold = threshold;
        this.fallbackRule = Objects.requireNonNull(fallbackRule, "fallbackRule must not be null");
    }

    @Override
    public String getName() {
        return "FreeOver$" + String.format("%.2f", threshold);
    }

    @Override
    public double calculateCost(ShippingOrder order) {
        if (order.getOrderTotal() >= threshold) {
            return 0.0;
        }
        return fallbackRule.calculateCost(order);
    }
}
