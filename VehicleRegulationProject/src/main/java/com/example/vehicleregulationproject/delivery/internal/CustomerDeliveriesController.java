package com.example.vehicleregulationproject.delivery.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.delivery.DeliveryDto;
import com.example.vehicleregulationproject.delivery.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/customers/{customerId}/deliveries", "/api/v2/customers/{customerId}/deliveries"})
public class CustomerDeliveriesController {

    private final DeliveryService deliveryService;
    private final CustomerService customerService;

    public CustomerDeliveriesController(DeliveryService deliveryService, CustomerService customerService) {
        this.deliveryService = deliveryService;
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryDto>> getCustomerDeliveries(
            @PathVariable UUID customerId,
            Authentication authentication
    ) {
        CustomerDtoV1 customer = customerService.getCustomerById(customerId);
        verifyAdminOrOwner(customer, authentication);
        List<DeliveryDto> deliveries = deliveryService.getAllDeliveries().stream()
                .filter(d -> customerId.equals(d.customerId()))
                .toList();
        return ResponseEntity.ok(deliveries);
    }

    private void verifyAdminOrOwner(CustomerDtoV1 customer, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !customer.getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("You can only view your own deliveries.");
        }
    }
}