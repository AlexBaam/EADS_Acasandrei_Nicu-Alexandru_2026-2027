package com.example.vehicleregulationproject.domain.delivery;

import com.example.vehicleregulationproject.domain.user.customer.CustomerEntity;
import com.example.vehicleregulationproject.domain.user.customer.CustomerRepository;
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
    private final CustomerRepository customerRepository;

    public DeliveryServiceImpl(DeliveryRepository deliveryRepository, CustomerRepository customerRepository) {
        this.deliveryRepository = deliveryRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public List<DeliveryDto> getAllDeliveries() {
        return deliveryRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public DeliveryDto getDeliveryById(UUID id) {
        DeliveryEntity delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Delivery not found with id: " + id));
        return mapToDto(delivery);
    }

    @Override
    @Transactional
    public DeliveryDto createDelivery(CreateDeliveryRequest request) {
        CustomerEntity customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + request.customerId()));

        DeliveryEntity delivery = new DeliveryEntity(customer, request.quantity(), request.notes());
        return mapToDto(deliveryRepository.save(delivery));
    }

    @Override
    @Transactional
    public DeliveryDto updateDelivery(UUID id, UpdateDeliveryRequest request) {
        DeliveryEntity delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Delivery not found with id: " + id));

        delivery.setQuantity(request.quantity());
        delivery.setNotes(request.notes());

        return mapToDto(deliveryRepository.save(delivery));
    }

    @Override
    @Transactional
    public void deleteDelivery(UUID id) {
        if (!deliveryRepository.existsById(id)) {
            throw new RuntimeException("Delivery not found with id: " + id);
        }
        deliveryRepository.deleteById(id);
    }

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