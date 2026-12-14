/**
 * Scenario module: a named set of vehicles and deliveries to be planned together.
 * Keeps only ids of vehicles/deliveries; checks them through the fleet and delivery public APIs.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Scenarios",
        allowedDependencies = {"fleet", "delivery", "shared"}
)
package com.example.vehicleregulationproject.scenario;
