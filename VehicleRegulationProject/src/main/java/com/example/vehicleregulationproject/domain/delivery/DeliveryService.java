package com.example.vehicleregulationproject.domain.delivery;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DeliveryService {
    List<DeliveryDto> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate);
    Double calculateTotalDemand();
}