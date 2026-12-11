/**
 * Task 2: Open/Closed Principle (OCP)
 *
 * Problem: Shipping cost calculation used an if/else chain on shipping type,
 * requiring modification of the calculator whenever a new shipping method is added.
 *
 * Fix: Introduce a ShippingStrategy interface so new shipping methods can be
 * added via new implementations without modifying ShippingCalculator.
 */
interface ShippingStrategy {
    String getName();
    double calculateCost(double weightKg);
}

class StandardShipping implements ShippingStrategy {
    @Override
    public String getName() {
        return "Standard";
    }

    @Override
    public double calculateCost(double weightKg) {
        return 50.0 + (weightKg * 10.0);
    }
}

class ExpressShipping implements ShippingStrategy {
    @Override
    public String getName() {
        return "Express";
    }

    @Override
    public double calculateCost(double weightKg) {
        return 120.0 + (weightKg * 25.0);
    }
}

class SameDayShipping implements ShippingStrategy {
    @Override
    public String getName() {
        return "Same-Day";
    }

    @Override
    public double calculateCost(double weightKg) {
        return 250.0 + (weightKg * 40.0);
    }
}

class ShippingCalculator {
    public double calculate(double weightKg, ShippingStrategy strategy) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }
        return strategy.calculateCost(weightKg);
    }
}

public class Task2_OCP {
    public static void main(String[] args) {
        ShippingCalculator calculator = new ShippingCalculator();
        double packageWeightKg = 3.5;

        ShippingStrategy[] strategies = {
            new StandardShipping(),
            new ExpressShipping(),
            new SameDayShipping()
        };

        for (ShippingStrategy strategy : strategies) {
            double cost = calculator.calculate(packageWeightKg, strategy);
            System.out.printf("%s shipping for %.1f kg = %.2f%n", strategy.getName(), packageWeightKg, cost);
        }
    }
}
