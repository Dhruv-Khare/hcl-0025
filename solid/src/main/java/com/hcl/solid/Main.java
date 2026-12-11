package com.hcl.solid;

import com.hcl.solid.task1_srp.Task1Demo;
import com.hcl.solid.task2_ocp.Task2Demo;
import com.hcl.solid.task3_lsp_isp.Task3Demo;
import com.hcl.solid.task4_dip.Task4Demo;

/**
 * Runs demonstrations for all four SOLID Refactoring Lab tasks.
 */
public class Main {
    public static void main(String[] args) {
        Task1Demo.main(args);
        System.out.println();
        Task2Demo.main(args);
        System.out.println();
        Task3Demo.main(args);
        System.out.println();
        Task4Demo.main(args);
    }
}
