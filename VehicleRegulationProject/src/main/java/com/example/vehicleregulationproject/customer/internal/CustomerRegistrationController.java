package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.customer.RegisterCustomerRequest;
import com.example.vehicleregulationproject.shared.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Same public URL as before (POST /api/auth/register/customer, still allowed without a token),
 * but the code now lives in the customer module, which owns what a "customer" is.
 */
@RestController
public class CustomerRegistrationController {

    private final CustomerService customerService;

    public CustomerRegistrationController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/api/auth/register/customer")
    public ResponseEntity<MessageResponse> registerCustomer(@RequestBody RegisterCustomerRequest request) {
        customerService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponse("Customer registered successfully"));
    }
}
