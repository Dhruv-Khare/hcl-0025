package com.hcl.solid.task3_lsp_isp.bird;

/**
 * Penguin is a Bird that swims instead of flying.
 */
public class Penguin implements Bird, Swimmable {
    @Override
    public String getName() {
        return "Penguin";
    }

    @Override
    public void eat() {
        System.out.println("Penguin is eating fish.");
    }

    @Override
    public void swim() {
        System.out.println("Penguin is swimming in icy water.");
    }
}
