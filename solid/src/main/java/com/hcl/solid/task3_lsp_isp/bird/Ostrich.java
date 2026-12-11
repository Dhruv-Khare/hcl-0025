package com.hcl.solid.task3_lsp_isp.bird;

/**
 * Ostrich is a Bird that does not fly; by not implementing Flyable,
 * it is safely substitutable wherever a Bird is expected.
 */
public class Ostrich implements Bird {
    @Override
    public String getName() {
        return "Ostrich";
    }

    @Override
    public void eat() {
        System.out.println("Ostrich is foraging for plants and insects.");
    }

    public void run() {
        System.out.println("Ostrich is running fast across the savanna.");
    }
}
