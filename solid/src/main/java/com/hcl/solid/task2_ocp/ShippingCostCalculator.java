package com.hcl.solid.task2_ocp;

import java.util.Objects;

/**
 * Open for extension (via ShippingRule implementations), closed for modification:
 * replaces the shipping-type if/else chain with polymorphic dispatch.
 */
public class ShippingCostCalculator {
    public double calculate(ShippingOrder order, ShippingRule rule) {
        Objects.requireNonNull(order, "order must not be null");
        Objects.requireNonNull(rule, "rule must not be null");
        return rule.calculateCost(order);
    }
}
