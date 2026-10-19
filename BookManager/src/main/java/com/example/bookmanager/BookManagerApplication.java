package com.example.bookmanager;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
public class BookManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookManagerApplication.class, args);
    }

    @Bean
    CommandLineRunner run(BorrowingService borrowingService) {
        return args -> {
            System.out.println("\n--- Initiating Borrowing Tests ---");

            try {
                System.out.println("\n[Test 1] M1 borrows B1...");
                borrowingService.borrowBook("M1", "B1");

                System.out.println("\n[Test 2] M2 tries to borrow B1 (Already taken by M1)...");
                borrowingService.borrowBook("M2", "B1");
            } catch (Exception e) {
                System.out.println("Runner caught exception: " + e.getMessage());
            }

            try {
                System.out.println("\n[Test 3] M1 tries to borrow a non-existent book...");
                borrowingService.borrowBook("M1", "B99");
            } catch (Exception e) {
                System.out.println("Runner caught exception: " + e.getMessage());
            }
        };
    }
}
