/**
 * Shared kernel: small, stable types every module may use
 * (Coordinates, error responses, common exceptions, global exception handler, web/OpenAPI config).
 * Depends on no other module. Keep it small: business logic does not belong here.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Shared kernel")
package com.example.vehicleregulationproject.shared;
