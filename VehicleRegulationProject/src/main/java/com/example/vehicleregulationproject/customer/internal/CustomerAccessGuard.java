package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * "Admin, or the customer him/herself" – one rule, used by BOTH API versions.
 * Before, the check lived only in the v1 controller and v2 GET /{id} had no check at all,
 * so in prod any logged-in user could read any customer through v2.
 */
@Component
public class CustomerAccessGuard {

    private final CustomerService customerService;

    public CustomerAccessGuard(CustomerService customerService) {
        this.customerService = customerService;
    }

    public void verifyAdminOrOwner(UUID customerId, Authentication authentication) {
        if (isAdmin(authentication)) {
            return;
        }
        CustomerDtoV1 customer = customerService.getCustomerById(customerId); // 404 if it does not exist
        if (!customer.getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to access or modify this customer profile.");
        }
    }

    public boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
