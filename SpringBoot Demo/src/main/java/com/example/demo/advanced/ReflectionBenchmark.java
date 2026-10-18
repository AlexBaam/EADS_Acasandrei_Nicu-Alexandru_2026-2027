package com.example.demo.advanced;

import java.io.File;

public class ReflectionBenchmark {
    public static void main(String[] args) {
        File classDir = new File("target/classes/com/example/demo/advanced/generated");
        String pkg = "com.example.demo.advanced.generated";

        ReflectionScanner reflectionScanner = new ReflectionScanner();
        reflectionScanner.scan(classDir, pkg);
    }

}
