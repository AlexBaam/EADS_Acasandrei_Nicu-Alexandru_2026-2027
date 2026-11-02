package com.example.vehicleregulationproject.domain.user.driver;

public record UpdateDriverRequest(
        String name,
        String phone
) {}