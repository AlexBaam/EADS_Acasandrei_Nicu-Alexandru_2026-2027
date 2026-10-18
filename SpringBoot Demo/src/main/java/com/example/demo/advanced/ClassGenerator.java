package com.example.demo.advanced;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// In this calss I will generate those 2000 classes asked for because it is way too time consuming to generate them by hand
public class ClassGenerator {
    public static void main(String[] args) throws IOException{
        File dir = new File("src/main/java/com/example/demo/advanced/generated");
        dir.mkdirs(); // Cream directory unde sa pun fisierele generate, comanda asta specific creaza toate directory necesare pana la cel final daca nu exista
        // Mai este si MKDIR ce face un directory simplu, dar da fail daca nu am tot ce trb pe parcurs

        //2000 packages for better results than 500
        for (int i = 1; i <= 2000; i++){
            File f = new File(dir, "ClasaDefault" + i + ".java");
            try (FileWriter writer = new FileWriter(f)){
                writer.write("package com.example.demo.advanced.generated;\n\n");

                // O data la 5 clase anotam cu MyComponent
                if (i % 5 == 0) {
                    writer.write("@com.example.demo.advanced.MyComponent\n");
                }

                //Deschiderea clasei
                writer.write("public class ClasaDefault" + i + " {\n");

                // Verificare daca clasa a fost scanata sau nu, o data la 1000 de clase, asta cere cerinta, asa verific daca ASM sau Reflection dau load sau nu clasei
                if (i % 1000 == 0) {
                    writer.write("    static { System.out.println(\">>> [INITIALIZED] Static block of ClasaDefault" + i +"executed!\"); }\n");
                }

                // Aici o inchid
                writer.write("}\n");
            }
        }

        System.out.println("Generarea de clase e gata, ar trebui sa fie 2000 de clase!");
    }
}
