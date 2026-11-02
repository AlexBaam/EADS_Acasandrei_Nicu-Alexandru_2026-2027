package com.example.vehicleregulationproject.domain.vehicle;

import java.util.List;
import java.util.UUID;

public interface VehicleService {
    List<VehicleDto> getAllVehicles();
    VehicleDto getVehicleById(UUID id);
    List<VehicleDto> getAvailableVehiclesWithMinCapacity(Double minCapacity);
    List<VehicleDto> getVehiclesWithDriverByDepot(UUID depotId);
    boolean updateAvailability(UUID vehicleId, boolean status);

    VehicleDto assignDriver(UUID vehicleId, UUID driverId);
}