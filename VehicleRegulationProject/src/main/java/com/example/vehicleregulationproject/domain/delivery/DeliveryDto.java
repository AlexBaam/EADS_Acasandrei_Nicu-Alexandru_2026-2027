package com.example.vehicleregulationproject.domain.delivery;

import java.time.Instant;

public record DeliveryDto(
        Long id,
        Long customerId,
        Double quantity,
        String notes,
        Instant timestamp
) {}