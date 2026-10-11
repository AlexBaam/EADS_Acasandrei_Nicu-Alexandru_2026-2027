package com.example.demo.homework;

import Interfaces.DataBasics;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Endpoint(id = "nicu-endpoint") // exposed at /actuator/nicu-endpoint
public class NicuActuatorEndpoint {
    private final DataBasics dataBasics;

    public NicuActuatorEndpoint(DataBasics dataBasics) {
        this.dataBasics = dataBasics;
    }

    @ReadOperation
    public Map<String, Object> info() {
        return Map.of(
                "fileName", dataBasics.getFileName(),
                "format", dataBasics.getFormat(),
                "recordCount", dataBasics.getInfo(),
                "beanUsed", dataBasics.getClass().getSimpleName()
        );
    }
}
