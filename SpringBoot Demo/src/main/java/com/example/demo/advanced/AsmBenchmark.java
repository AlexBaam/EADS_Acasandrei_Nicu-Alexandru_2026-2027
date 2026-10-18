package com.example.demo.advanced;

import java.io.File;

public class AsmBenchmark {
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        AsmScanner asmScanner = new AsmScanner();
        asmScanner.scan(classDir, pkg);
    }
}
