package com.example.demo.homework;

import com.example.demo.Interfaces.DataBasics;
import org.springframework.boot.CommandLineRunner;

public class RunApp implements CommandLineRunner {
    private final DataBasics dataBasics;

    public RunApp(DataBasics dataBasics){
        this.dataBasics = dataBasics;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Reading File: " + dataBasics.getFileName());
        System.out.println("Information loaded:");
        for (String record : dataBasics.getInfo()) {
            System.out.println(" -> " + record);
        }
    }
}
