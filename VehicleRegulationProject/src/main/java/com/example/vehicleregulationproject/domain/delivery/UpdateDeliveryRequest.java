package com.example.vehicleregulationproject.domain.delivery;

public record UpdateDeliveryRequest(
        Double quantity,
        String notes
) {}