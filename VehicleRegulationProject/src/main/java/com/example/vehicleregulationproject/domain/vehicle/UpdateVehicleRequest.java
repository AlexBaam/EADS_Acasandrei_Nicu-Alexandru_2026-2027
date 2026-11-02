package com.example.vehicleregulationproject.domain.vehicle;

public record UpdateVehicleRequest(
        String name,
        Double capacity,
        Boolean available
) {}