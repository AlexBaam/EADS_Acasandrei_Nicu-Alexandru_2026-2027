package com.example.vehicleregulationproject.domain.delivery;

import java.time.Instant;
import java.util.UUID;

public record DeliveryDto(
        UUID id,
        UUID customerId,
        Double quantity,
        String notes,
        Instant timestamp
) {}