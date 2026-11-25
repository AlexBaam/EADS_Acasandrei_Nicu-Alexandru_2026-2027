package com.example.vehicleregulationproject.delivery;

public record UpdateDeliveryRequest(
        Double quantity,
        String notes
) {}