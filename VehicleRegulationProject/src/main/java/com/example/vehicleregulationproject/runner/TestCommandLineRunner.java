package com.example.vehicleregulationproject.runner;
import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.entity.*;
import com.example.vehicleregulationproject.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TestCommandLineRunner implements CommandLineRunner {

    private final DepotService depotService;
    private final DriverService driverService;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final DeliveryService deliveryService;

    public TestCommandLineRunner(DepotService depotService,
                                 DriverService driverService,
                                 CustomerService customerService,
                                 VehicleService vehicleService,
                                 DeliveryService deliveryService) {
        this.depotService = depotService;
        this.driverService = driverService;
        this.customerService = customerService;
        this.vehicleService = vehicleService;
        this.deliveryService = deliveryService;
    }

    @Override
    public void run(String... args) {

        // 1. Create and Persist Depot
        Depot centralDepot = new Depot("ACME Hub", new Coordinates(47.1585, 27.6014));
        centralDepot = depotService.save(centralDepot);
        System.out.println("[SAVED] Depot: " + centralDepot);

        // 2. Create and Persist Driver
        Driver driver1 = new Driver("John Doe", "john.doe@vros.com", "+40722222222");
        driver1 = driverService.save(driver1);
        System.out.println("[SAVED] Driver: " + driver1);

        // 3. Create and Persist Vehicle (with Depot and Driver assigned)
        Vehicle truck = new Vehicle("MAN TGX Delivery", 1200.0, centralDepot);
        truck.setDriver(driver1);
        truck = vehicleService.save(truck);
        System.out.println("[SAVED] Vehicle: " + truck);

        // 4. Create and Persist Customer
        Customer customer = new Customer(
                "Acme Corp",
                "orders@acme.com",
                "+40711111111",
                "Strada Strazii 1, Iasi",
                new Coordinates(47.1569, 27.5867)
        );
        customer = customerService.save(customer);
        System.out.println("[SAVED] Customer: " + customer);

        // 5. Create Deliveries for the Customer
        Delivery del1 = new Delivery(customer, 250.0, "Fragile medical supplies");
        Delivery del2 = new Delivery(customer, 400.0, "Standard parcel box");
        deliveryService.save(del1);
        deliveryService.save(del2);
        System.out.println("[SAVED] Deliveries registered for Customer " + customer.getId());

        System.out.println("\n--- Query Verifications ---");

        // (a) Derived Query: Available vehicles with capacity >= 1000.0
        List<Vehicle> availableVehicles = vehicleService.findAvailableWithMinCapacity(1000.0);
        System.out.println("[DERIVED QUERY] Available vehicles (capacity >= 1000): " + availableVehicles.size());

        // (b) Explicit JPQL Query: Vehicles with assigned driver by depot
        List<Vehicle> assignedVehicles = vehicleService.findVehiclesWithDriverByDepot(centralDepot.getId());
        System.out.println("[JPQL QUERY] Vehicles with driver at Depot " + centralDepot.getId() + ": " + assignedVehicles.size());

        // (c) Derived/Aggregated JPQL Query: Total demand
        Double totalDemand = deliveryService.getTotalDemand();
        System.out.println("[JPQL AGGREGATE] Total Delivery Demand across system: " + totalDemand + " kg");

        // (d) Modifying Transactional Query: Update vehicle availability status
        System.out.println("[BEFORE UPDATE] Truck available: " + truck.getAvailable());
        boolean updated = vehicleService.updateAvailability(truck.getId(), false);
        System.out.println("[MODIFYING QUERY] Updated vehicle status? " + updated);

        Vehicle reloadedTruck = vehicleService.findById(truck.getId()).orElseThrow();
        System.out.println("[AFTER UPDATE] Truck available: " + reloadedTruck.getAvailable());
    }
}