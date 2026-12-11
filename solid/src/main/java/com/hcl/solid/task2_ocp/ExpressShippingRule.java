package com.hcl.solid.task2_ocp;

/**
 * Express shipping: $12.00 base fee plus $2.50 per kg and $0.05 per km.
 */
public class ExpressShippingRule implements ShippingRule {
    private static final double BASE_FEE = 12.0;
    private static final double PER_KG_RATE = 2.5;
    private static final double PER_KM_RATE = 0.05;

    @Override
    public String getName() {
        return "Express";
    }

    @Override
    public double calculateCost(ShippingOrder order) {
        return BASE_FEE
                + PER_KG_RATE * order.getWeightKg()
                + PER_KM_RATE * order.getDistanceKm();
    }
}
