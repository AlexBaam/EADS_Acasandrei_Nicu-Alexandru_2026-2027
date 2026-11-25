/**
 * Customer module: customer profiles (address, coordinates) on top of a user account,
 * registration, and the versioned /api/v1 and /api/v2 customer endpoints.
 * Publishes {@link com.example.vehicleregulationproject.customer.CustomerDeletedEvent}.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Customers",
        allowedDependencies = {"identity", "shared"}
)
package com.example.vehicleregulationproject.customer;
