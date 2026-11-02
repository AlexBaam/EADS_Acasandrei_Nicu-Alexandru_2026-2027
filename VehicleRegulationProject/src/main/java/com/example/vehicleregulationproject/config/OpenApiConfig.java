package com.example.vehicleregulationproject.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Vehicle Regulation & Routing Project API",
                version = "1.0",
                description = "REST API documentation for managing Customers, Drivers, Depots, Vehicles, and Scenarios."
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Development Server")
)
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Paste your JWT token here to authenticate requests."
)
public class OpenApiConfig {
}