package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV2;
import com.example.vehicleregulationproject.customer.CustomerService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v2/customers")
public class CustomerControllerV2 {

    private final CustomerService customerService;

    public CustomerControllerV2(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping(value = "/{id}", produces = {org.springframework.http.MediaType.APPLICATION_JSON_VALUE, org.springframework.http.MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CustomerDtoV2> getCustomerByIdV2(@PathVariable UUID id, Authentication authentication) {
        var customer = customerService.getCustomerById(id);

        CustomerDtoV2 dtoV2 = new CustomerDtoV2(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCoordinates() != null ? customer.getCoordinates().getLatitude() : null,
                customer.getCoordinates() != null ? customer.getCoordinates().getLongitude() : null
        );

        dtoV2.add(linkTo(methodOn(CustomerControllerV2.class).getCustomerByIdV2(id, authentication)).withSelfRel());

        return ResponseEntity.ok()
                .header("Deprecation", "false") // V2 is current
                .body(dtoV2);
    }
}