package com.example.vehicleregulationproject.advanced;

import com.example.vehicleregulationproject.entity.Delivery;

import java.time.Instant;
import java.util.List;

public interface DeliveryRepositoryAdvanced {
    List<Delivery> searchDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate);
}
