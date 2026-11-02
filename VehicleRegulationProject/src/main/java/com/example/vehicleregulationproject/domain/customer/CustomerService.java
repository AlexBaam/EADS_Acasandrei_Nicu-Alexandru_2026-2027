package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import java.time.Instant;
import java.util.List;

public interface CustomerService {
    List<CustomerDto> getAllCustomers();
    CustomerDto getCustomerById(Long id);
    CustomerDto getCustomerByEmail(String email);

    // For advanced
    List<DeliveryDto> searchCustomerDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate);
}