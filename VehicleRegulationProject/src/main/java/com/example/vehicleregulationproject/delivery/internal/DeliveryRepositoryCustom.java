package com.example.vehicleregulationproject.delivery.internal;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DeliveryRepositoryCustom {
    List<DeliveryEntity> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate);
}