package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.customer.UpdateCustomerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Customers API, version 1 – DEPRECATED, see docs/API_VERSIONING.md.
 * Every response carries Deprecation / Sunset / Link headers (ApiV1DeprecationInterceptor),
 * and @Deprecated makes Swagger UI show these operations as deprecated.
 */
@Deprecated(since = "2.0")
@Tag(name = "Customers v1 (deprecated)", description = "Sunset on 30 Jun 2027 – use /api/v2/customers")
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerControllerV1 {

    private final CustomerService customerService;
    private final CustomerAccessGuard accessGuard;
    private final CustomerModelAssemblerV1 assembler;

    public CustomerControllerV1(CustomerService customerService,
                                CustomerAccessGuard accessGuard,
                                CustomerModelAssemblerV1 assembler) {
        this.customerService = customerService;
        this.accessGuard = accessGuard;
        this.assembler = assembler;
    }

    @Operation(summary = "The logged-in customer's own profile")
    @GetMapping("/me")
    public ResponseEntity<CustomerDtoV1> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(assembler.toModel(customerService.getCustomerByEmail(authentication.getName())));
    }

    @Operation(summary = "All customers (ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CollectionModel<CustomerDtoV1>> getAllCustomers() {
        return ResponseEntity.ok(assembler.toCollectionModel(customerService.getAllCustomers()));
    }

    @Operation(summary = "One customer (ADMIN or the customer)")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CustomerDtoV1> getCustomerById(@PathVariable UUID id, Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication);
        return ResponseEntity.ok(assembler.toModel(customerService.getCustomerById(id)));
    }

    @Operation(summary = "Update a customer (ADMIN or the customer)")
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDtoV1> updateCustomer(@PathVariable UUID id,
                                                        @RequestBody UpdateCustomerRequest request,
                                                        Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication);
        return ResponseEntity.ok(assembler.toModel(customerService.updateCustomer(id, request)));
    }

    @Operation(summary = "Delete a customer (ADMIN or the customer); their deliveries are removed by an event")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id, Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
