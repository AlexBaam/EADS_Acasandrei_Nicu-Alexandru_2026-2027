package com.example.vehicleregulationproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching // For caching
public class VehicleRegulationProjectApplication {
    public static void main(String[] args) {
        SpringApplication.run(VehicleRegulationProjectApplication.class, args);
    }
}