package com.example.demo.advanced;

import java.io.File;
import java.util.Set;

public class BenchmarkRunner {
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        ReflectionScanner reflectionScanner = new ReflectionScanner();
        AsmScanner asmScanner = new AsmScanner();

        // 1. Verify both find the exact same components
        Set<String> asmResults = asmScanner.scan(classDir, pkg);
        Set<String> reflResults = reflectionScanner.scan(classDir, pkg);

        System.out.println("ASM found: " + asmResults.size());
        System.out.println("Reflection found: " + reflResults.size());
        System.out.println("Results match: " + asmResults.equals(reflResults));

        // 2. Warm-up runs
        for (int i = 0; i < 5; i++) {
            asmScanner.scan(classDir, pkg);
            reflectionScanner.scan(classDir, pkg);
        }

        // 3. Measured runs (ASM)
        long startAsm = System.nanoTime();
        for (int i = 0; i < 10; i++) {
            asmScanner.scan(classDir, pkg);
        }
        long asmDurationMs = (System.nanoTime() - startAsm) / 1_000_000 / 10;

        // 4. Measured runs (Reflection)
        long startRefl = System.nanoTime();
        for (int i = 0; i < 10; i++) {
            reflectionScanner.scan(classDir, pkg);
        }
        long reflDurationMs = (System.nanoTime() - startRefl) / 1_000_000 / 10;

        System.out.println("\nAverage Time (ASM): " + asmDurationMs + " ms");
        System.out.println("Average Time (Reflection): " + reflDurationMs + " ms");
    }

    /*
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        AsmScanner asmScanner = new AsmScanner();
        asmScanner.scan(classDir, pkg);
    }
     */

    /*
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        ReflectionScanner reflectionScanner = new ReflectionScanner();
        reflectionScanner.scan(classDir, pkg);
    }
     */
}