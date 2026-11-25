package com.example.vehicleregulationproject.delivery;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Public API of the delivery module. Other modules may call only this interface
 * and the DTOs in this package, never anything inside delivery.internal.
 */
public interface DeliveryService {
    List<DeliveryDto> getAllDeliveries();
    DeliveryDto getDeliveryById(UUID id);
    DeliveryDto createDelivery(CreateDeliveryRequest request);
    DeliveryDto updateDelivery(UUID id, UpdateDeliveryRequest request);
    void deleteDelivery(UUID id);

    List<DeliveryDto> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate);
    Double calculateTotalDemand();

    /** Removes every delivery of a customer. Triggered by the CustomerDeletedEvent. */
    int deleteAllForCustomer(UUID customerId);
}
