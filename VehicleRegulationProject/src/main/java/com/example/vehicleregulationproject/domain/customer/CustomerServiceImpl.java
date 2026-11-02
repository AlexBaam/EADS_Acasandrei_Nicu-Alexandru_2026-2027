package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import com.example.vehicleregulationproject.domain.delivery.DeliveryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, DeliveryRepository deliveryRepository) {
        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerDto getCustomerById(Long id) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        return mapToDto(customer);
    }

    @Override
    public CustomerDto getCustomerByEmail(String email) {
        CustomerEntity customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found with email: " + email));
        return mapToDto(customer);
    }

    @Override
    public List<DeliveryDto> searchCustomerDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        // Ensure customer exists first (optional but good practice)
        getCustomerById(customerId);

        List<DeliveryEntity> deliveries = deliveryRepository.searchDeliveries(customerId, minQuantity, fromDate, toDate);

        return deliveries.stream()
                .map(d -> new DeliveryDto(
                        d.getId(),
                        d.getCustomer().getId(),
                        d.getQuantity(),
                        d.getNotes(),
                        d.getTimestamp()
                ))
                .collect(Collectors.toList());
    }

    private CustomerDto mapToDto(CustomerEntity customer) {
        return new CustomerDto(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCoordinates()
        );
    }
}