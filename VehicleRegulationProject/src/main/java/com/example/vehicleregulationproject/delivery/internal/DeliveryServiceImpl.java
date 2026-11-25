package com.example.vehicleregulationproject.delivery.internal;

import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.delivery.CreateDeliveryRequest;
import com.example.vehicleregulationproject.delivery.DeliveryDto;
import com.example.vehicleregulationproject.delivery.DeliveryService;
import com.example.vehicleregulationproject.delivery.UpdateDeliveryRequest;
import com.example.vehicleregulationproject.shared.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    // Synchronous call through the customer module's PUBLIC API (not its repository).
    private final CustomerService customerService;

    public DeliveryServiceImpl(DeliveryRepository deliveryRepository, CustomerService customerService) {
        this.deliveryRepository = deliveryRepository;
        this.customerService = customerService;
    }

    @Override
    public List<DeliveryDto> getAllDeliveries() {
        return deliveryRepository.findAll().stream().map(this::mapToDto).toList();
    }

    @Override
    public DeliveryDto getDeliveryById(UUID id) {
        return mapToDto(findOrThrow(id));
    }

    @Override
    @Transactional
    @CacheEvict(value = "deliveriesCache", allEntries = true)
    public DeliveryDto createDelivery(CreateDeliveryRequest request) {
        // There is no database foreign key to customers any more (see V3 migration),
        // so the delivery module checks the rule itself, by asking the customer module.
        if (!customerService.exists(request.customerId())) {
            throw new ResourceNotFoundException("Customer not found with id: " + request.customerId());
        }
        DeliveryEntity delivery = new DeliveryEntity(request.customerId(), request.quantity(), request.notes());
        return mapToDto(deliveryRepository.save(delivery));
    }

    @Override
    @Transactional
    @CacheEvict(value = "deliveriesCache", allEntries = true)
    public DeliveryDto updateDelivery(UUID id, UpdateDeliveryRequest request) {
        DeliveryEntity delivery = findOrThrow(id);
        delivery.setQuantity(request.quantity());
        delivery.setNotes(request.notes());
        return mapToDto(deliveryRepository.save(delivery));
    }

    @Override
    @Transactional
    @CacheEvict(value = "deliveriesCache", allEntries = true)
    public void deleteDelivery(UUID id) {
        if (!deliveryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Delivery not found with id: " + id);
        }
        deliveryRepository.deleteById(id);
    }

    @Override
    @Cacheable(value = "deliveriesCache", key = "{#customerId, #minQuantity, #fromDate, #toDate}")
    public List<DeliveryDto> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        return deliveryRepository.searchDeliveries(customerId, minQuantity, fromDate, toDate).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public Double calculateTotalDemand() {
        return deliveryRepository.calculateTotalDemand();
    }

    @Override
    @Transactional
    @CacheEvict(value = "deliveriesCache", allEntries = true)
    public int deleteAllForCustomer(UUID customerId) {
        return deliveryRepository.deleteAllByCustomerId(customerId);
    }

    private DeliveryEntity findOrThrow(UUID id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found with id: " + id));
    }

    private DeliveryDto mapToDto(DeliveryEntity d) {
        return new DeliveryDto(d.getId(), d.getCustomerId(), d.getQuantity(), d.getNotes(), d.getTimestamp());
    }
}
