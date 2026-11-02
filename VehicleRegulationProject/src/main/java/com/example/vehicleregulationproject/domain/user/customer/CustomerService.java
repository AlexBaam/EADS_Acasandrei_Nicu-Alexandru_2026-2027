package com.example.vehicleregulationproject.domain.user.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CustomerService {
    List<CustomerDto> getAllCustomers();
    CustomerDto getCustomerById(UUID id);
    CustomerDto getCustomerByEmail(String email);

    // Add these two lines for CRUD operations
    CustomerDto updateCustomer(UUID id, UpdateCustomerRequest request);
    void deleteCustomer(UUID id);

    // For advanced
    List<DeliveryDto> searchCustomerDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate);
}