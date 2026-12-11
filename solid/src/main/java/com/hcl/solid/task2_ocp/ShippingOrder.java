package com.hcl.solid.task2_ocp;

/**
 * Value object containing order attributes needed to compute shipping costs.
 */
public final class ShippingOrder {
    private final double weightKg;
    private final double distanceKm;
    private final double orderTotal;

    public ShippingOrder(double weightKg, double distanceKm, double orderTotal) {
        if (weightKg < 0 || distanceKm < 0 || orderTotal < 0) {
            throw new IllegalArgumentException("Weight, distance, and order total must be non-negative");
        }
        this.weightKg = weightKg;
        this.distanceKm = distanceKm;
        this.orderTotal = orderTotal;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getOrderTotal() {
        return orderTotal;
    }
}
