package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV2;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.customer.UpdateCustomerRequestV2;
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
 * Customers API, version 2 – CURRENT.
 * Differences from v1 (breaking, hence a new version): "name" -> "fullName",
 * nested "coordinates" -> flat "latitude"/"longitude".
 * v2 offers every v1 operation, so clients can move over completely before v1's sunset.
 */
@Tag(name = "Customers v2", description = "Current customer API")
@RestController
@RequestMapping("/api/v2/customers")
public class CustomerControllerV2 {

    private final CustomerService customerService;
    private final CustomerAccessGuard accessGuard;
    private final CustomerModelAssemblerV2 assembler;

    public CustomerControllerV2(CustomerService customerService,
                                CustomerAccessGuard accessGuard,
                                CustomerModelAssemblerV2 assembler) {
        this.customerService = customerService;
        this.accessGuard = accessGuard;
        this.assembler = assembler;
    }

    @Operation(summary = "The logged-in customer's own profile")
    @GetMapping(value = "/me", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CustomerDtoV2> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(assembler.toModel(customerService.getCustomerByEmail(authentication.getName())));
    }

    @Operation(summary = "All customers (ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CollectionModel<CustomerDtoV2>> getAllCustomers() {
        return ResponseEntity.ok(assembler.toCollectionModel(customerService.getAllCustomers()));
    }

    @Operation(summary = "One customer (ADMIN or the customer). JSON or XML via the Accept header.")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CustomerDtoV2> getCustomerById(@PathVariable UUID id, Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication); // was missing in v2 before
        return ResponseEntity.ok(assembler.toModel(customerService.getCustomerById(id)));
    }

    @Operation(summary = "Update a customer (ADMIN or the customer), v2 field names")
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDtoV2> updateCustomer(@PathVariable UUID id,
                                                        @RequestBody UpdateCustomerRequestV2 request,
                                                        Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication);
        return ResponseEntity.ok(assembler.toModel(customerService.updateCustomer(id, request.toUpdateRequest())));
    }

    @Operation(summary = "Delete a customer (ADMIN or the customer)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id, Authentication authentication) {
        accessGuard.verifyAdminOrOwner(id, authentication);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
