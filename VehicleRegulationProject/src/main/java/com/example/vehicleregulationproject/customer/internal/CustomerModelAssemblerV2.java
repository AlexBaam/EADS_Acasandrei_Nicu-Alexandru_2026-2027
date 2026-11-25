package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerDtoV2;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Converts the version-independent customer (returned by CustomerService) into the v2
 * representation and adds the v2 links. The service layer knows nothing about versions:
 * a version is only a different REPRESENTATION of the same resource.
 */
@Component
public class CustomerModelAssemblerV2 implements RepresentationModelAssembler<CustomerDtoV1, CustomerDtoV2> {

    @Override
    public CustomerDtoV2 toModel(CustomerDtoV1 c) {
        CustomerDtoV2 dto = new CustomerDtoV2(
                c.getId(),
                c.getName(),
                c.getEmail(),
                c.getPhone(),
                c.getAddress(),
                c.getCoordinates() != null ? c.getCoordinates().getLatitude() : null,
                c.getCoordinates() != null ? c.getCoordinates().getLongitude() : null
        );
        dto.add(linkTo(methodOn(CustomerControllerV2.class).getCustomerById(c.getId(), null)).withSelfRel());
        dto.add(linkTo(CustomerControllerV2.class).slash(c.getId()).slash("deliveries").withRel("deliveries"));
        dto.add(linkTo(CustomerControllerV2.class).withRel("customers"));
        return dto;
    }

    @Override
    public CollectionModel<CustomerDtoV2> toCollectionModel(Iterable<? extends CustomerDtoV1> customers) {
        return RepresentationModelAssembler.super.toCollectionModel(customers)
                .add(linkTo(CustomerControllerV2.class).withSelfRel());
    }
}
