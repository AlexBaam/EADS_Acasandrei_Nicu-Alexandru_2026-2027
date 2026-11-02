package com.example.vehicleregulationproject.domain.delivery;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public DeliveryServiceImpl(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    // Caching remains active here, but now returns safe DTOs
    @Override
    @Cacheable(value = "deliveriesCache", key = "{#customerId, #minQuantity, #fromDate, #toDate}")
    public List<DeliveryDto> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        return deliveryRepository.searchDeliveries(customerId, minQuantity, fromDate, toDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Double calculateTotalDemand() {
        return deliveryRepository.calculateTotalDemand();
    }

    private DeliveryDto mapToDto(DeliveryEntity d) {
        return new DeliveryDto(d.getId(), d.getCustomer().getId(), d.getQuantity(), d.getNotes(), d.getTimestamp());
    }
}