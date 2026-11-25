package com.example.vehicleregulationproject.delivery;

import java.util.UUID;

public record CreateDeliveryRequest(
        UUID customerId,
        Double quantity,
        String notes
) {}