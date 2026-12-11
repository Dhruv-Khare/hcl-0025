package com.hcl.solid.task3_lsp_isp;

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
import java.util.List;

/**
 * Demonstrates Task 3 (LSP + ISP): Bird hierarchy and segregated Machine interfaces.
 */
public class Task3Demo {
    public static void main(String[] args) {
        System.out.println("=== Task 3: Liskov Substitution & Interface Segregation (LSP + ISP) ===");

        Sparrow sparrow = new Sparrow();
        Ostrich ostrich = new Ostrich();
        Penguin penguin = new Penguin();

        BirdSanctuary sanctuary = new BirdSanctuary();
        List<Bird> allBirds = Arrays.asList(sparrow, ostrich, penguin);
        sanctuary.feedAll(allBirds);
        sanctuary.makeFly(Collections.<Flyable>singletonList(sparrow));
        sanctuary.makeSwim(Collections.<Swimmable>singletonList(penguin));
        ostrich.run();

        Printer simplePrinter = new SimplePrinter();
        simplePrinter.print("Invoice #1001");

        BasicPhotocopier copier = new BasicPhotocopier();
        String copy = copier.scan();
        copier.print(copy);

        AllInOnePrinter allInOne = new AllInOnePrinter();
        Printer asPrinter = allInOne;
        Scanner asScanner = allInOne;
        FaxMachine asFax = allInOne;
        asPrinter.print("Contract.pdf");
        asScanner.scan();
        asFax.fax("Signed Contract", "+1-555-0199");
    }
}
