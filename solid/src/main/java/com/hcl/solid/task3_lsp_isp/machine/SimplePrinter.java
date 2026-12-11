package com.hcl.solid.task3_lsp_isp.machine;

/**
 * Simple printer implements only Printer instead of a fat Machine interface.
 */
public class SimplePrinter implements Printer {
    @Override
    public void print(String document) {
        System.out.println("[SimplePrinter] Printing: " + document);
    }
}
