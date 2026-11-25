package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.identity.Role;
import com.example.vehicleregulationproject.identity.UserAccounts;
import com.example.vehicleregulationproject.identity.UserEntity;
import com.example.vehicleregulationproject.shared.Coordinates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEV PROFILE ONLY: demo data so there is something to call the API with.
 * Lab 5 says "assume a single depot", so we create exactly one, plus a driver and a vehicle.
 * Runs only when the depots table is empty, so restarting the app does not duplicate data.
 *
 * Lives in the fleet module because depots, vehicles and drivers are fleet data.
 * The driver's login account is created through identity's public UserAccounts API.
 */
@Component
@Profile("dev")
@Order(2)
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final DepotRepository depotRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final UserAccounts userAccounts;

    public DevDataSeeder(DepotRepository depotRepository, VehicleRepository vehicleRepository,
                         DriverRepository driverRepository, UserAccounts userAccounts) {
        this.depotRepository = depotRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.userAccounts = userAccounts;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (depotRepository.count() > 0) {
            return;
        }

        DepotEntity depot = depotRepository.save(
                new DepotEntity("Main HQ Depot", new Coordinates(47.1585, 27.6014)) // Iasi
        );

        DriverEntity driver = null;
        if (!userAccounts.emailExists("driver@vros.local")) {
            UserEntity driverUser = userAccounts.register(
                    "Test Driver", "driver@vros.local", "driver123", Role.DRIVER, "0700000000");
            driver = driverRepository.save(new DriverEntity(driverUser));
        }

        VehicleEntity van = new VehicleEntity("Ford Transit Van", 1500.0, depot);
        van.setDriver(driver);
        vehicleRepository.save(van);

        log.info("Seeded dev data: 1 depot, 1 driver (driver@vros.local / driver123), 1 vehicle");
    }
}
