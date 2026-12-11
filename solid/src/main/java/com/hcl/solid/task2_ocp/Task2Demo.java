package com.hcl.solid.task2_ocp;

import java.util.Arrays;
import java.util.List;

/**
 * Demonstrates Task 2 (OCP): adding new shipping rules without editing ShippingCostCalculator.
 */
public class Task2Demo {
    public static void main(String[] args) {
        System.out.println("=== Task 2: Open/Closed Principle (OCP) ===");
        ShippingCostCalculator calculator = new ShippingCostCalculator();
        ShippingOrder order = new ShippingOrder(4.0, 120.0, 150.0);

        List<ShippingRule> rules = Arrays.asList(
                new StandardShippingRule(),
                new ExpressShippingRule(),
                new OvernightShippingRule(),
                new FreeOverThresholdShippingRule(100.0, new StandardShippingRule())
        );

        for (ShippingRule rule : rules) {
            double cost = calculator.calculate(order, rule);
            System.out.printf("%s shipping cost: $%.2f%n", rule.getName(), cost);
        }
    }
}
