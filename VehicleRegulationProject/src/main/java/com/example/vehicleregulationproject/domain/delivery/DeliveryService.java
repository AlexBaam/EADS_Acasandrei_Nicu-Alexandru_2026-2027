package com.example.vehicleregulationproject.domain.delivery;

import java.time.Instant;
import java.util.List;

public interface DeliveryService {
    List<DeliveryDto> searchDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate);
    Double calculateTotalDemand();
}