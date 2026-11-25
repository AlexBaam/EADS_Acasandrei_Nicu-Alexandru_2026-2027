package com.example.vehicleregulationproject.delivery.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.delivery.DeliveryDto;
import com.example.vehicleregulationproject.delivery.DeliveryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * "A customer's deliveries".
 * The URL is unchanged (/api/v1/customers/{id}/deliveries), but the code now lives in the
 * delivery module, because deliveries are delivery data. Before, this endpoint was in the
 * customer controller, which forced customer -> delivery while delivery -> customer also
 * existed: a dependency cycle. Now only delivery -> customer remains.
 */
@RestController
// Same handler under both API versions: the delivery list looks the same in v1 and v2.
@RequestMapping({"/api/v1/customers/{customerId}/deliveries", "/api/v2/customers/{customerId}/deliveries"})
public class CustomerDeliveriesController {

    private final DeliveryService deliveryService;
    private final CustomerService customerService;

    public CustomerDeliveriesController(DeliveryService deliveryService, CustomerService customerService) {
        this.deliveryService = deliveryService;
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryDto>> searchCustomerDeliveries(
            @PathVariable UUID customerId,
            @RequestParam(required = false) Double minQuantity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate,
            Authentication authentication
    ) {
        CustomerDtoV1 customer = customerService.getCustomerById(customerId); // 404 if missing
        verifyAdminOrOwner(customer, authentication);
        return ResponseEntity.ok(deliveryService.searchDeliveries(customerId, minQuantity, fromDate, toDate));
    }

    private void verifyAdminOrOwner(CustomerDtoV1 customer, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !customer.getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("You can only view your own deliveries.");
        }
    }
}
