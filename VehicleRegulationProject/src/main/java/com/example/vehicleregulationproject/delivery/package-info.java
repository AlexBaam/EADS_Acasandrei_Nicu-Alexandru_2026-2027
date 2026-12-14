/**
 * Delivery module: delivery requests (customer, quantity, notes, timestamp).
 *
 * Public API: the types in this package (DeliveryService + DTOs).
 * Implementation: delivery.internal (entity, repositories, controllers, listener).
 *
 * allowedDependencies documents AND enforces (via ApplicationModules.verify()) that this module
 * may only use the public API of the customer module and the shared kernel.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Deliveries",
        allowedDependencies = {"customer", "shared"}
)
package com.example.vehicleregulationproject.delivery;
