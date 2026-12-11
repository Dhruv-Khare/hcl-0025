package com.hcl.solid.task2_ocp;

/**
 * Overnight air shipping: $25.00 base fee plus $4.00 per kg and $0.10 per km.
 */
public class OvernightShippingRule implements ShippingRule {
    private static final double BASE_FEE = 25.0;
    private static final double PER_KG_RATE = 4.0;
    private static final double PER_KM_RATE = 0.10;

    @Override
    public String getName() {
        return "Overnight";
    }

    @Override
    public double calculateCost(ShippingOrder order) {
        return BASE_FEE
                + PER_KG_RATE * order.getWeightKg()
                + PER_KM_RATE * order.getDistanceKm();
    }
}
