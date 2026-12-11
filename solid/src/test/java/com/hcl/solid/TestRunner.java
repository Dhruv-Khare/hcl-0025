package com.hcl.solid;

import com.hcl.solid.task1_srp.UserServiceTest;
import com.hcl.solid.task2_ocp.ShippingCostCalculatorTest;
import com.hcl.solid.task3_lsp_isp.BirdAndMachineTest;
import com.hcl.solid.task4_dip.OrderNotificationServiceTest;

/**
 * Runs all unit tests across Tasks 1 through 4.
 */
public class TestRunner {
    public static void main(String[] args) {
        UserServiceTest.runAll();
        System.out.println("[PASS] Task 1 (SRP) tests passed.");

        ShippingCostCalculatorTest.runAll();
        System.out.println("[PASS] Task 2 (OCP) tests passed.");

        BirdAndMachineTest.runAll();
        System.out.println("[PASS] Task 3 (LSP + ISP) tests passed.");

        OrderNotificationServiceTest.runAll();
        System.out.println("[PASS] Task 4 (DIP) tests passed.");

        System.out.println("All SOLID Refactoring Lab tests passed.");
    }
}
