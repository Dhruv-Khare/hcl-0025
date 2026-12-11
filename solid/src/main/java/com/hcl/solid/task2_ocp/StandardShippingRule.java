package com.hcl.solid.task2_ocp;

/**
 * Standard ground shipping: $5.00 base fee plus $1.50 per kg.
 */
public class StandardShippingRule implements ShippingRule {
    private static final double BASE_FEE = 5.0;
    private static final double PER_KG_RATE = 1.5;

    @Override
    public String getName() {
        return "Standard";
    }

    @Override
    public double calculateCost(ShippingOrder order) {
        return BASE_FEE + PER_KG_RATE * order.getWeightKg();
    }
}
