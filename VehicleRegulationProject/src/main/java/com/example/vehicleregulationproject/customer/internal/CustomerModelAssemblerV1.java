package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * HATEOAS: ONE place that decides which links a v1 customer carries, so every endpoint
 * (list, by id, /me, update) returns the same links.
 *
 *  self       -> this customer
 *  deliveries -> this customer's deliveries (related resource, served by the delivery module)
 *  customers  -> the customer collection
 *  successor-version -> the same customer in v2 (helps clients migrate, see API_VERSIONING.md)
 */
@Component
@SuppressWarnings("deprecation") // links to the deprecated v1 controller on purpose
public class CustomerModelAssemblerV1 implements RepresentationModelAssembler<CustomerDtoV1, CustomerDtoV1> {

    @Override
    public CustomerDtoV1 toModel(CustomerDtoV1 customer) {
        customer.add(linkTo(methodOn(CustomerControllerV1.class).getCustomerById(customer.getId(), null)).withSelfRel());
        // Built from the URL only: the customer module must not depend on the delivery module.
        customer.add(linkTo(CustomerControllerV1.class).slash(customer.getId()).slash("deliveries").withRel("deliveries"));
        customer.add(linkTo(CustomerControllerV1.class).withRel("customers"));
        customer.add(linkTo(CustomerControllerV2.class).slash(customer.getId()).withRel("successor-version"));
        return customer;
    }

    @Override
    public CollectionModel<CustomerDtoV1> toCollectionModel(Iterable<? extends CustomerDtoV1> customers) {
        return RepresentationModelAssembler.super.toCollectionModel(customers)
                .add(linkTo(CustomerControllerV1.class).withSelfRel());
    }
}
