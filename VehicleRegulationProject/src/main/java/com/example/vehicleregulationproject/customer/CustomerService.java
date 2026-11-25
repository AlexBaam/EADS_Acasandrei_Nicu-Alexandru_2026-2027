package com.example.vehicleregulationproject.customer;

import java.util.List;
import java.util.UUID;

/**
 * Public API of the customer module.
 * Used synchronously by other modules, e.g. delivery asks exists(...) before creating a delivery.
 */
public interface CustomerService {
    CustomerDtoV1 registerCustomer(RegisterCustomerRequest request);

    List<CustomerDtoV1> getAllCustomers();
    CustomerDtoV1 getCustomerById(UUID id);
    CustomerDtoV1 getCustomerByEmail(String email);
    boolean exists(UUID id);

    CustomerDtoV1 updateCustomer(UUID id, UpdateCustomerRequest request);

    /** Deletes the customer and publishes a {@link CustomerDeletedEvent}. */
    void deleteCustomer(UUID id);
}
