/**
 * Fleet module: depots, vehicles (capacity, availability) and drivers.
 * A vehicle starts and ends its route at its depot and has at most one driver.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Fleet",
        allowedDependencies = {"identity", "shared"}
)
package com.example.vehicleregulationproject.fleet;
