package com.example.vehicleregulationproject.runner;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.entity.*;
import com.example.vehicleregulationproject.repository.*;
import com.example.vehicleregulationproject.service.DeliveryService;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class TestCommandLineRunner implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final DeliveryService deliveryService;
    private final Faker faker = new Faker();

    public TestCommandLineRunner(CustomerRepository customerRepository, DeliveryService deliveryService) {
        this.customerRepository = customerRepository;
        this.deliveryService = deliveryService;
    }

    @Override
    public void run(String... args) {
        System.out.println("Starting data seeding with DataFaker");

        List<Customer> customers = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Customer c = new Customer(
                    faker.name().fullName(),
                    faker.internet().emailAddress(),
                    faker.phoneNumber().cellPhone(),
                    faker.address().fullAddress(),
                    new Coordinates(
                            Double.valueOf(faker.address().latitude()),
                            Double.valueOf(faker.address().longitude())
                    )
            );
            customers.add(c);
        }
        customerRepository.saveAll(customers);

        List<Delivery> deliveries = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            Customer randomCustomer = customers.get(faker.random().nextInt(customers.size()));
            Delivery d = new Delivery(
                    randomCustomer,
                    faker.number().randomDouble(2, 10, 1000),
                    faker.lorem().sentence()
            );
            d.setTimestamp(Instant.now().minus(faker.number().numberBetween(0, 30), ChronoUnit.DAYS));
            deliveries.add(d);
        }
        deliveryService.saveAll(deliveries);
        System.out.println("Data seeding complete");

        System.out.println("\nTesting Criteria API & Cache");
        Long testCustomerId = customers.get(0).getId();

        long start1 = System.currentTimeMillis();
        List<Delivery> result1 = deliveryService.searchDeliveries(testCustomerId, 50.0, null, null);
        long end1 = System.currentTimeMillis();
        System.out.println("First read (Uncached) took: " + (end1 - start1) + " ms. Found: " + result1.size());

        long start2 = System.currentTimeMillis();
        List<Delivery> result2 = deliveryService.searchDeliveries(testCustomerId, 50.0, null, null);
        long end2 = System.currentTimeMillis();
        System.out.println("Second read (Cached) took: " + (end2 - start2) + " ms. Found: " + result2.size());
    }
}