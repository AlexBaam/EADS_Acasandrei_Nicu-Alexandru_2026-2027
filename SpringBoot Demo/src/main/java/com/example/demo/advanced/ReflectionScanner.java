package com.example.demo.advanced;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class ReflectionScanner {
    // metoda ce va scana un folder
    public Set<String> scan(File folder, String packageName) {
        Set<String> components = new HashSet<>();
        File[] files = folder.listFiles((d, name) -> name.endsWith(".class"));
        if (files == null) return components;

        for (File file : files) {
            String className = packageName + "." + file.getName().replace(".class", "");
            try {
                // Class.forName triggers class loading
                Class<?> clazz = Class.forName(className, false, Thread.currentThread().getContextClassLoader());
                if (clazz.isAnnotationPresent(MyComponent.class)) {
                    components.add(className);
                }
            } catch (Throwable t) {
                System.err.println("Reflection failed for " + className + ": " + t.getMessage());
            }
        }
        return components;
    }
}
