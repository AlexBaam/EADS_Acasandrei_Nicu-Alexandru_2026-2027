package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.fleet.CreateVehicleRequest;
import com.example.vehicleregulationproject.fleet.UpdateVehicleRequest;
import com.example.vehicleregulationproject.fleet.VehicleDto;
import com.example.vehicleregulationproject.fleet.VehicleService;

import com.example.vehicleregulationproject.fleet.DriverDto;
import com.example.vehicleregulationproject.fleet.DriverService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final DriverService driverService;

    public VehicleController(VehicleService vehicleService, DriverService driverService) {
        this.vehicleService = vehicleService;
        this.driverService = driverService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<VehicleDto>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    public ResponseEntity<VehicleDto> getVehicleById(@PathVariable UUID id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return ResponseEntity.ok(vehicleService.getVehicleById(id));
        }

        VehicleDto vehicle = vehicleService.getVehicleById(id);
        DriverDto driver = driverService.getDriverByEmail(authentication.getName());
        if (vehicle.driverId() == null || !vehicle.driverId().equals(driver.id())) {
            throw new AccessDeniedException("You are not authorized to view this vehicle.");
        }

        return ResponseEntity.ok(vehicle);
    }

    @GetMapping("/driver/{driverId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    public ResponseEntity<VehicleDto> getVehicleByDriverId(@PathVariable UUID driverId, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            DriverDto driver = driverService.getDriverByEmail(authentication.getName());
            if (!driver.id().equals(driverId)) {
                throw new AccessDeniedException("You can only view your own vehicle information.");
            }
        }
        return ResponseEntity.ok(vehicleService.getVehicleByDriverId(driverId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleDto> createVehicle(@RequestBody CreateVehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.createVehicle(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleDto> updateVehicle(@PathVariable UUID id, @RequestBody UpdateVehicleRequest request) {
        return ResponseEntity.ok(vehicleService.updateVehicle(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVehicle(@PathVariable UUID id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}