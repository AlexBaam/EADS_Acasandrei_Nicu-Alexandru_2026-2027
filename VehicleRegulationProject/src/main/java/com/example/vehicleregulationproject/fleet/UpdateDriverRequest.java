package com.example.vehicleregulationproject.fleet;

public record UpdateDriverRequest(
        String name,
        String phone
) {}