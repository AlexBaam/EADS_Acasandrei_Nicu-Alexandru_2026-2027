package com.example.vehicleregulationproject.domain.delivery;

import java.util.UUID;

public record CreateDeliveryRequest(
        UUID customerId,
        Double quantity,
        String notes
) {}