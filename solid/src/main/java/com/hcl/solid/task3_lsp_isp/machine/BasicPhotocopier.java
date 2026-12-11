package com.hcl.solid.task3_lsp_isp.machine;

/**
 * Photocopier implements only Printer and Scanner (no forced FaxMachine dependency).
 */
public class BasicPhotocopier implements Printer, Scanner {
    @Override
    public void print(String document) {
        System.out.println("[BasicPhotocopier] Printing: " + document);
    }

    @Override
    public String scan() {
        String scanned = "Scanned page from BasicPhotocopier";
        System.out.println("[BasicPhotocopier] " + scanned);
        return scanned;
    }
}
