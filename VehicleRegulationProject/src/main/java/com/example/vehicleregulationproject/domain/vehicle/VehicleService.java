package com.example.vehicleregulationproject.domain.vehicle;

import java.util.List;
import java.util.UUID;

public interface VehicleService {
    List<VehicleDto> getAllVehicles();
    VehicleDto getVehicleById(UUID id);
    VehicleDto getVehicleByDriverId(UUID driverId); // <-- Added
    List<VehicleDto> getAvailableVehiclesWithMinCapacity(Double minCapacity);
    List<VehicleDto> getVehiclesWithDriverByDepot(UUID depotId);
    boolean updateAvailability(UUID vehicleId, boolean status);

    VehicleDto createVehicle(CreateVehicleRequest request); // <-- Added
    VehicleDto updateVehicle(UUID id, UpdateVehicleRequest request); // <-- Added
    void deleteVehicle(UUID id); // <-- Added
    VehicleDto assignDriver(UUID vehicleId, UUID driverId);
}