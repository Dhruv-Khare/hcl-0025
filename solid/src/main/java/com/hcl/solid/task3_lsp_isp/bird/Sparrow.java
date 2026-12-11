package com.hcl.solid.task3_lsp_isp.bird;

/**
 * Sparrow can both eat (Bird) and fly (Flyable).
 */
public class Sparrow implements Bird, Flyable {
    @Override
    public String getName() {
        return "Sparrow";
    }

    @Override
    public void eat() {
        System.out.println("Sparrow is pecking seeds.");
    }

    @Override
    public void fly() {
        System.out.println("Sparrow is flying through the sky.");
    }
}
