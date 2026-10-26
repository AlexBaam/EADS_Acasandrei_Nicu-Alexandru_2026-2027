package com.example.vehicleregulationproject.service;

import com.example.vehicleregulationproject.entity.Delivery;
import com.example.vehicleregulationproject.repository.DeliveryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public Delivery save(Delivery delivery) {
        return deliveryRepository.save(delivery);
    }

    public List<Delivery> findAll() {
        return deliveryRepository.findAll();
    }

    public Optional<Delivery> findById(Long id) {
        return deliveryRepository.findById(id);
    }

    public List<Delivery> findByCustomerId(Long customerId) {
        return deliveryRepository.findByCustomerId(customerId);
    }

    public Double getTotalDemand() {
        return deliveryRepository.calculateTotalDemand();
    }
}