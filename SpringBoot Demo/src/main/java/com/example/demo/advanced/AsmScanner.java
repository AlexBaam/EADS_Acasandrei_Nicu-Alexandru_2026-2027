package com.example.demo.advanced;

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashSet;
import java.util.Set;

public class AsmScanner {

    public Set<String> scan(File folder, String packageName) {
        Set<String> components = new HashSet<>();
        File[] files = folder.listFiles((d, name) -> name.endsWith(".class"));
        if (files == null) return components;

        String targetAnnotation = "Lcom/example/demo/advanced/MyComponent;";

        for (File file : files) {
            try (FileInputStream in = new FileInputStream(file)) {
                ClassReader reader = new ClassReader(in);
                boolean[] hasAnnotation = new boolean[1];

                reader.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                        if (descriptor.equals(targetAnnotation)) {
                            hasAnnotation[0] = true;
                        }
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

                if (hasAnnotation[0]) {
                    components.add(packageName + "." + file.getName().replace(".class", ""));
                }
            } catch (Exception e) {
                System.err.println("ASM failed for " + file.getName() + ": " + e.getMessage());
            }
        }
        return components;
    }
}