package com.example.demo.advanced;

import java.io.File;

public class BenchmarkRunner {
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        ReflectionScanner reflectionScanner = new ReflectionScanner();
        AsmScanner asmScanner = new AsmScanner();

        long startAsm = System.nanoTime();
        int asmFound = asmScanner.scan(classDir, pkg).size();
        long asmDurationMs = (System.nanoTime() - startAsm) / 1_000_000;
        System.out.println("ASM Time: " + asmDurationMs + " ms (Found: " + asmFound + ")");

        long startRefl = System.nanoTime();
        int reflFound = reflectionScanner.scan(classDir, pkg).size();
        long reflDurationMs = (System.nanoTime() - startRefl) / 1_000_000;
        System.out.println("Reflection Time: " + reflDurationMs + " ms (Found: " + reflFound + ")");

        System.out.println("\nSame number of annoted classes found? " + (asmFound == reflFound));
    }
}