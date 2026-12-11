package com.hcl.solid.task2_ocp;

import com.hcl.solid.Assertions;

/**
 * Unit tests for Task 2 (OCP): ShippingRule implementations and ShippingCostCalculator.
 */
public class ShippingCostCalculatorTest {
    public static void runAll() {
        testExistingShippingRules();
        testNewShippingRuleWorksWithoutEditingCalculator();
    }

    private static void testExistingShippingRules() {
        ShippingCostCalculator calculator = new ShippingCostCalculator();
        ShippingOrder order = new ShippingOrder(4.0, 100.0, 80.0);

        Assertions.assertEquals(11.0, calculator.calculate(order, new StandardShippingRule()), 0.001,
                "Standard shipping calculation mismatch");
        Assertions.assertEquals(27.0, calculator.calculate(order, new ExpressShippingRule()), 0.001,
                "Express shipping calculation mismatch");
        Assertions.assertEquals(51.0, calculator.calculate(order, new OvernightShippingRule()), 0.001,
                "Overnight shipping calculation mismatch");
    }

    private static void testNewShippingRuleWorksWithoutEditingCalculator() {
        ShippingCostCalculator calculator = new ShippingCostCalculator();
        ShippingOrder highValueOrder = new ShippingOrder(4.0, 100.0, 150.0);
        ShippingOrder lowValueOrder = new ShippingOrder(4.0, 100.0, 50.0);

        ShippingRule freeOver100 = new FreeOverThresholdShippingRule(100.0, new StandardShippingRule());
        Assertions.assertEquals(0.0, calculator.calculate(highValueOrder, freeOver100), 0.001,
                "Orders meeting threshold should qualify for free shipping");
        Assertions.assertEquals(11.0, calculator.calculate(lowValueOrder, freeOver100), 0.001,
                "Orders below threshold should use fallback rule");

        ShippingRule flatRateRule = new ShippingRule() {
            @Override
            public String getName() {
                return "FlatRate";
            }

            @Override
            public double calculateCost(ShippingOrder o) {
                return 9.99;
            }
        };
        Assertions.assertEquals(9.99, calculator.calculate(lowValueOrder, flatRateRule), 0.001,
                "New ShippingRule implementation should work without changing ShippingCostCalculator");
    }
}
