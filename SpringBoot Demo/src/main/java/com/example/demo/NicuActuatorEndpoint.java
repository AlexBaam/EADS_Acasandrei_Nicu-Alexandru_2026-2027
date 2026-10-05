package com.example.demo;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Endpoint(id = "nicu-endpoint") // exposed at /actuator/nicu-endpoint
public class NicuActuatorEndpoint {
    @ReadOperation
    public Map<String, Object> getOtherValues() {
        return Map.of("greeting", "The Nicu endpoint says hello or something idk!");
    }
}
