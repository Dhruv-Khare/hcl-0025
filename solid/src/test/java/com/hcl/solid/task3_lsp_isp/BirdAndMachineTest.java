package com.hcl.solid.task3_lsp_isp;

import com.hcl.solid.Assertions;
import com.hcl.solid.task3_lsp_isp.bird.Bird;
import com.hcl.solid.task3_lsp_isp.bird.BirdSanctuary;
import com.hcl.solid.task3_lsp_isp.bird.Flyable;
import com.hcl.solid.task3_lsp_isp.bird.Ostrich;
import com.hcl.solid.task3_lsp_isp.bird.Penguin;
import com.hcl.solid.task3_lsp_isp.bird.Sparrow;
import com.hcl.solid.task3_lsp_isp.bird.Swimmable;
import com.hcl.solid.task3_lsp_isp.machine.AllInOnePrinter;
import com.hcl.solid.task3_lsp_isp.machine.BasicPhotocopier;
import com.hcl.solid.task3_lsp_isp.machine.FaxMachine;
import com.hcl.solid.task3_lsp_isp.machine.Printer;
import com.hcl.solid.task3_lsp_isp.machine.Scanner;
import com.hcl.solid.task3_lsp_isp.machine.SimplePrinter;

import java.util.Arrays;
import java.util.Collections;

/**
 * Unit tests for Task 3 (LSP + ISP): Bird substitution and segregated Machine capabilities.
 */
public class BirdAndMachineTest {
    public static void runAll() {
        testBirdLspSubstitution();
        testMachineInterfaceSegregation();
    }

    private static void testBirdLspSubstitution() {
        Sparrow sparrow = new Sparrow();
        Ostrich ostrich = new Ostrich();
        Penguin penguin = new Penguin();

        BirdSanctuary sanctuary = new BirdSanctuary();
        sanctuary.feedAll(Arrays.<Bird>asList(sparrow, ostrich, penguin));
        sanctuary.makeFly(Collections.<Flyable>singletonList(sparrow));
        sanctuary.makeSwim(Collections.<Swimmable>singletonList(penguin));

        Assertions.assertTrue(!(ostrich instanceof Flyable),
                "Ostrich should not implement Flyable");
        Assertions.assertTrue(!(penguin instanceof Flyable),
                "Penguin should not implement Flyable");
    }

    private static void testMachineInterfaceSegregation() {
        SimplePrinter simplePrinter = new SimplePrinter();
        BasicPhotocopier photocopier = new BasicPhotocopier();
        AllInOnePrinter allInOne = new AllInOnePrinter();

        Assertions.assertTrue(simplePrinter instanceof Printer, "SimplePrinter must implement Printer");
        Assertions.assertTrue(!(simplePrinter instanceof Scanner),
                "SimplePrinter must not be forced to implement Scanner");
        Assertions.assertTrue(!(simplePrinter instanceof FaxMachine),
                "SimplePrinter must not be forced to implement FaxMachine");

        Assertions.assertTrue(photocopier instanceof Printer && photocopier instanceof Scanner,
                "BasicPhotocopier must implement Printer and Scanner");
        Assertions.assertTrue(!(photocopier instanceof FaxMachine),
                "BasicPhotocopier must not be forced to implement FaxMachine");

        Assertions.assertTrue(allInOne instanceof Printer
                && allInOne instanceof Scanner
                && allInOne instanceof FaxMachine,
                "AllInOnePrinter must implement all three segregated interfaces");

        Assertions.assertEquals("Scanned page from BasicPhotocopier", photocopier.scan(),
                "BasicPhotocopier scan output mismatch");
    }
}
