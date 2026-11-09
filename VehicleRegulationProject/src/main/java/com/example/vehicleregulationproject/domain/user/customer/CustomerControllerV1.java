package com.example.vehicleregulationproject.domain.user.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerControllerV1 {

    private final CustomerService customerService;

    public CustomerControllerV1(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerDtoV1> getMyProfile(Authentication authentication) {
        CustomerDtoV1 myProfile = customerService.getCustomerByEmail(authentication.getName());
        return ResponseEntity.ok(myProfile);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerDtoV1>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // Accessible if you are an Admin OR the owner of the ID
    @GetMapping(value = "/{id}", produces = {org.springframework.http.MediaType.APPLICATION_JSON_VALUE, org.springframework.http.MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CustomerDtoV1> getCustomerById(@PathVariable UUID id, Authentication authentication) {
        verifyOwnership(id, authentication);
        CustomerDtoV1 customerDto = customerService.getCustomerById(id);

        customerDto.add(linkTo(methodOn(CustomerControllerV1.class).getCustomerById(id, authentication)).withSelfRel());
        customerDto.add(linkTo(methodOn(CustomerControllerV1.class).searchCustomerDeliveries(id, null, null, null, authentication)).withRel("deliveries"));

        return ResponseEntity.ok(customerDto);
    }

    // Accessible if you are an Admin OR the owner of the ID
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDtoV1> updateCustomer(@PathVariable UUID id, @RequestBody UpdateCustomerRequest request, Authentication authentication) {
        verifyOwnership(id, authentication);
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    // Accessible if you are an Admin OR the owner of the ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id, Authentication authentication) {
        verifyOwnership(id, authentication);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/deliveries")
    public ResponseEntity<List<DeliveryDto>> searchCustomerDeliveries(
            @PathVariable UUID id,
            @RequestParam(required = false) Double minQuantity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate,
            Authentication authentication
    ) {
        verifyOwnership(id, authentication);
        return ResponseEntity.ok(customerService.searchCustomerDeliveries(id, minQuantity, fromDate, toDate));
    }

    /**
     * Verifies that the authenticated user is either an ADMIN or the owner of the requested customer profile.
     */
    private void verifyOwnership(UUID customerId, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return; // Admins bypass the ownership check
        }

        // For regular users, check if their authenticated email matches the customer's email
        CustomerDtoV1 customer = customerService.getCustomerById(customerId);
        if (!customer.getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to access or modify this customer profile.");
        }
    }
}