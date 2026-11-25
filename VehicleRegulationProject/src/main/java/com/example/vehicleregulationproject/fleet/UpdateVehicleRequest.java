package com.example.vehicleregulationproject.fleet;

public record UpdateVehicleRequest(
        String name,
        Double capacity,
        Boolean available
) {}