package com.example.vehicleregulationproject.customer;

import com.example.vehicleregulationproject.shared.Coordinates;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.constraints.NotNull;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.util.UUID;

@JacksonXmlRootElement(localName = "customer")
// HAL names: a list of these is rendered as "_embedded": { "customers": [ ... ] }
@Relation(collectionRelation = "customers", itemRelation = "customer")
public class CustomerDtoV1 extends RepresentationModel<CustomerDtoV1> {

        @NotNull
        private UUID id;
        @NotNull
        private String name;
        private String email;
        private String phone;
        private String address;
        private Coordinates coordinates;

        public CustomerDtoV1(UUID id, String name, String email, String phone, String address, Coordinates coordinates) {
                this.id = id;
                this.name = name;
                this.email = email;
                this.phone = phone;
                this.address = address;
                this.coordinates = coordinates;
        }

        // Getters
        public UUID getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public Coordinates getCoordinates() { return coordinates; }
}