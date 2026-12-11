package com.hcl.solid.task3_lsp_isp.machine;

/**
 * Multi-function office device implementing Printer, Scanner, and FaxMachine.
 */
public class AllInOnePrinter implements Printer, Scanner, FaxMachine {
    @Override
    public void print(String document) {
        System.out.println("[AllInOnePrinter] Printing: " + document);
    }

    @Override
    public String scan() {
        String scanned = "Scanned page from AllInOnePrinter";
        System.out.println("[AllInOnePrinter] " + scanned);
        return scanned;
    }

    @Override
    public void fax(String document, String recipientNumber) {
        System.out.println("[AllInOnePrinter] Faxing '" + document + "' to " + recipientNumber);
    }
}
