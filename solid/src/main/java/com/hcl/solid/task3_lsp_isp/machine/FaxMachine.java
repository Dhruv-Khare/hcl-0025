package com.hcl.solid.task3_lsp_isp.machine;

/**
 * Segregated interface for faxing capability (ISP).
 */
public interface FaxMachine {
    void fax(String document, String recipientNumber);
}
