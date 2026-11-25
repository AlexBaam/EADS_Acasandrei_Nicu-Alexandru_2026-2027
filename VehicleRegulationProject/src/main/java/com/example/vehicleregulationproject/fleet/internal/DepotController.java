package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.fleet.DepotDto;
import com.example.vehicleregulationproject.fleet.DepotRequest;
import com.example.vehicleregulationproject.fleet.DepotService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/depots")
public class DepotController {

    private final DepotService depotService;

    public DepotController(DepotService depotService) {
        this.depotService = depotService;
    }

    // Admins and Drivers can view depots
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    public ResponseEntity<List<DepotDto>> getAllDepots() {
        return ResponseEntity.ok(depotService.getAllDepots());
    }

    // Admins and Drivers can view specific depots
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER')")
    public ResponseEntity<DepotDto> getDepotById(@PathVariable UUID id) {
        return ResponseEntity.ok(depotService.getDepotById(id));
    }

    // ONLY Admins can create
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepotDto> createDepot(@RequestBody DepotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(depotService.createDepot(request));
    }

    // ONLY Admins can update
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepotDto> updateDepot(@PathVariable UUID id, @RequestBody DepotRequest request) {
        return ResponseEntity.ok(depotService.updateDepot(id, request));
    }

    // ONLY Admins can delete
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDepot(@PathVariable UUID id) {
        depotService.deleteDepot(id);
        return ResponseEntity.noContent().build();
    }
}