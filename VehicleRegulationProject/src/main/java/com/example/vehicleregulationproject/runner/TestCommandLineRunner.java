package com.example.vehicleregulationproject.runner;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import com.example.vehicleregulationproject.domain.user.customer.CustomerEntity;
import com.example.vehicleregulationproject.domain.user.customer.CustomerRepository;
import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import com.example.vehicleregulationproject.domain.delivery.DeliveryRepository;
import com.example.vehicleregulationproject.domain.delivery.DeliveryService;
import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class TestCommandLineRunner implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;
    private final DeliveryService deliveryService;
    private final PasswordEncoder passwordEncoder;
    private final Faker faker = new Faker();

    public TestCommandLineRunner(CustomerRepository customerRepository,
                                 DeliveryRepository deliveryRepository,
                                 DeliveryService deliveryService,
                                 PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryService = deliveryService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() == 0) {
            System.out.println("Database is empty. Starting data seeding with DataFaker...");

            String defaultPassword = passwordEncoder.encode("password123");

            List<CustomerEntity> customers = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                UserEntity user = new UserEntity(
                        faker.name().fullName(),
                        faker.internet().emailAddress() + UUID.randomUUID().toString().substring(0, 5), // Ensure unique emails
                        defaultPassword,
                        Role.CUSTOMER,
                        faker.phoneNumber().cellPhone()
                );

                CustomerEntity c = new CustomerEntity(
                        user,
                        faker.address().fullAddress(),
                        new Coordinates(
                                Double.valueOf(faker.address().latitude()),
                                Double.valueOf(faker.address().longitude())
                        )
                );
                customers.add(c);
            }
            customerRepository.saveAll(customers);

            List<DeliveryEntity> deliveries = new ArrayList<>();
            for (int i = 0; i < 5000; i++) {
                CustomerEntity randomCustomer = customers.get(faker.random().nextInt(customers.size()));
                DeliveryEntity d = new DeliveryEntity(
                        randomCustomer,
                        faker.number().randomDouble(2, 10, 1000),
                        faker.lorem().sentence()
                );
                d.setTimestamp(Instant.now().minus(faker.number().numberBetween(0, 30), ChronoUnit.DAYS));
                deliveries.add(d);
            }
            deliveryRepository.saveAll(deliveries);
            System.out.println("Data seeding complete!");
        } else {
            System.out.println("Database already contains data. Skipping Faker seeding.");
        }

        System.out.println("\nTesting Criteria API & Cache");

        List<CustomerEntity> allCustomers = customerRepository.findAll();
        if (!allCustomers.isEmpty()) {
            UUID testCustomerId = allCustomers.get(0).getId();

            long start1 = System.currentTimeMillis();
            List<DeliveryDto> result1 = deliveryService.searchDeliveries(testCustomerId, 50.0, null, null);
            long end1 = System.currentTimeMillis();
            System.out.println("First read (Uncached) took: " + (end1 - start1) + " ms. Found: " + result1.size());

            long start2 = System.currentTimeMillis();
            List<DeliveryDto> result2 = deliveryService.searchDeliveries(testCustomerId, 50.0, null, null);
            long end2 = System.currentTimeMillis();
            System.out.println("Second read (Cached) took: " + (end2 - start2) + " ms. Found: " + result2.size());
        }
    }
}