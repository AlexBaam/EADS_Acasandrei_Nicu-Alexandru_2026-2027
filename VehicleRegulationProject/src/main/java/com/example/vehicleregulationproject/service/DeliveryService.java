package com.example.vehicleregulationproject.service;

import com.example.vehicleregulationproject.entity.Delivery;
import com.example.vehicleregulationproject.repository.DeliveryRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public DeliveryService(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    @Transactional
    public void saveAll(List<Delivery> deliveries) {
        deliveryRepository.saveAll(deliveries);
    }

    // This method caches results based on the search parameters
    @Cacheable(value = "deliveriesCache", key = "{#customerId, #minQuantity, #fromDate, #toDate}")
    public List<Delivery> searchDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        return deliveryRepository.searchDeliveries(customerId, minQuantity, fromDate, toDate);
    }
}