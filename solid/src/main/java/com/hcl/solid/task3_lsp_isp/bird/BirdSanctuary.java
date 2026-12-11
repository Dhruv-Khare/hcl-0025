package com.hcl.solid.task3_lsp_isp.bird;

import java.util.List;

/**
 * Demonstrates Liskov Substitution: every Bird can be fed, every Flyable can fly,
 * and every Swimmable can swim without runtime exceptions.
 */
public class BirdSanctuary {
    public void feedAll(List<Bird> birds) {
        for (Bird bird : birds) {
            bird.eat();
        }
    }

    public void makeFly(List<Flyable> flyers) {
        for (Flyable flyer : flyers) {
            flyer.fly();
        }
    }

    public void makeSwim(List<Swimmable> swimmers) {
        for (Swimmable swimmer : swimmers) {
            swimmer.swim();
        }
    }
}
