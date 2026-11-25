package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.fleet.DriverDto;
import com.example.vehicleregulationproject.fleet.DriverService;
import com.example.vehicleregulationproject.fleet.UpdateDriverRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    // Only Admins can see the full list of drivers
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DriverDto>> getAllDrivers() {
        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    // Only Admins can see the list of available drivers
    @GetMapping("/available")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DriverDto>> getAvailableDrivers() {
        return ResponseEntity.ok(driverService.getAvailableDrivers());
    }

    // Convenience endpoint for a driver to get their own data
    @GetMapping("/me")
    public ResponseEntity<DriverDto> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(driverService.getDriverByEmail(authentication.getName()));
    }

    // Accessible if you are an Admin OR the owner of the ID
    @GetMapping("/{id}")
    public ResponseEntity<DriverDto> getDriverById(@PathVariable UUID id, Authentication authentication) {
        verifyOwnership(id, authentication);
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

    // Accessible if you are an Admin OR the owner of the ID
    @PutMapping("/{id}")
    public ResponseEntity<DriverDto> updateDriver(@PathVariable UUID id, @RequestBody UpdateDriverRequest request, Authentication authentication) {
        verifyOwnership(id, authentication);
        return ResponseEntity.ok(driverService.updateDriver(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDriver(@PathVariable UUID id) {
        driverService.deleteDriver(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Verifies that the authenticated user is either an ADMIN or the owner of the requested driver profile.
     */
    private void verifyOwnership(UUID driverId, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        DriverDto driver = driverService.getDriverById(driverId);
        if (!driver.email().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to access or modify this driver profile.");
        }
    }
}