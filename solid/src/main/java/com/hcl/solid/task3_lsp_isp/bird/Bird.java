package com.hcl.solid.task3_lsp_isp.bird;

/**
 * Base abstraction containing capabilities shared by all birds.
 * Flight is intentionally separated into Flyable so non-flying birds never break LSP.
 */
public interface Bird {
    String getName();

    void eat();
}
