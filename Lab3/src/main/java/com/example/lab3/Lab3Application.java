package com.example.lab3;

import com.example.lab3.compulsory.Client;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class    Lab3Application {

    public static void main(String[] args) {
        SpringApplication.run(Lab3Application.class, args);

        System.out.println("http://localhost:8080");
    }

    // Run our Client when the app starts
    @Bean
    CommandLineRunner run(Client client) {
        return args -> client.doWork();
    }
}
