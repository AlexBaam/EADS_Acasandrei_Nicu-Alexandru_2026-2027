package com.example.vehicleregulationproject.domain.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerDto> getMyProfile() {
        Long currentUserId = 1L; // Placeholder for JWT security context
        return ResponseEntity.ok(customerService.getCustomerById(currentUserId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // Advanced search endpoint
    // Example usage: /api/customers/1/deliveries?minQuantity=50.0&fromDate=2023-01-01T00:00:00Z
    @GetMapping("/{id}/deliveries")
    public ResponseEntity<List<DeliveryDto>> searchCustomerDeliveries(
            @PathVariable Long id,
            @RequestParam(required = false) Double minQuantity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate
    ) {
        return ResponseEntity.ok(customerService.searchCustomerDeliveries(id, minQuantity, fromDate, toDate));
    }
}