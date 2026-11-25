package com.example.vehicleregulationproject.customer;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.constraints.NotNull;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;
import java.util.UUID;

@JacksonXmlRootElement(localName = "customer")
// HAL names: a list of these is rendered as "_embedded": { "customers": [ ... ] }
@Relation(collectionRelation = "customers", itemRelation = "customer")
public class CustomerDtoV2 extends RepresentationModel<CustomerDtoV2> {

    @NotNull
    private UUID id;
    @NotNull
    private String fullName; // Changed field name in V2!
    private String email;
    private String phone;
    private String address;
    private Double latitude;   // Flattened coordinates for V2
    private Double longitude;

    public CustomerDtoV2(UUID id, String fullName, String email, String phone, String address, Double latitude, Double longitude) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}