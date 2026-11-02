package com.example.vehicleregulationproject.domain.delivery;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface DeliveryService {
    List<DeliveryDto> getAllDeliveries();
    DeliveryDto getDeliveryById(UUID id);
    DeliveryDto createDelivery(CreateDeliveryRequest request);
    DeliveryDto updateDelivery(UUID id, UpdateDeliveryRequest request);
    void deleteDelivery(UUID id);

    List<DeliveryDto> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate);
    Double calculateTotalDemand();
}