package com.example.vehicleregulationproject.domain.user.customer;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.example.vehicleregulationproject.common.Coordinates;
import java.util.UUID;

@JacksonXmlRootElement(localName = "customer") // Ptr a permite sa faca ori json or xml ca content type
public record CustomerDto(
        UUID id,
        String name,
        String email,
        String phone,
        String address,
        Coordinates coordinates
) {}