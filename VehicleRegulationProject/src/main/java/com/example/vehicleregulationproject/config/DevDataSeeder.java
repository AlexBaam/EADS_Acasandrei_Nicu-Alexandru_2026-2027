package com.example.vehicleregulationproject.config;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.depot.DepotEntity;
import com.example.vehicleregulationproject.domain.depot.DepotRepository;
import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import com.example.vehicleregulationproject.domain.user.common.UserRepository;
import com.example.vehicleregulationproject.domain.user.driver.DriverEntity;
import com.example.vehicleregulationproject.domain.user.driver.DriverRepository;
import com.example.vehicleregulationproject.domain.vehicle.VehicleEntity;
import com.example.vehicleregulationproject.domain.vehicle.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEV PROFILE ONLY: demo data so there is something to call the API with.
 * Lab 5 says "assume a single depot", so we create exactly one, plus a driver and a vehicle.
 * Runs only when the depots table is empty, so restarting the app does not duplicate data.
 */
@Component
@Profile("dev")
@Order(2)
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final DepotRepository depotRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(DepotRepository depotRepository, VehicleRepository vehicleRepository,
                         DriverRepository driverRepository, UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.depotRepository = depotRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
        if (userRepository.findByEmail("driver@vros.local").isEmpty()) {
            UserEntity driverUser = new UserEntity(
                    "Test Driver", "driver@vros.local",
                    passwordEncoder.encode("driver123"), Role.DRIVER, "0700000000");
            driver = driverRepository.save(new DriverEntity(driverUser)); // cascades to users
        }

        VehicleEntity van = new VehicleEntity("Ford Transit Van", 1500.0, depot);
        van.setDriver(driver);
        vehicleRepository.save(van);

        log.info("Seeded dev data: 1 depot, 1 driver (driver@vros.local / driver123), 1 vehicle");
    }
}
