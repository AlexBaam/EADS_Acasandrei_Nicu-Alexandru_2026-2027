package com.example.vehicleregulationproject.domain.vehicle;

import com.example.vehicleregulationproject.domain.user.driver.DriverEntity;
import com.example.vehicleregulationproject.domain.user.driver.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, DriverRepository driverRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
    }

    @Override
    public List<VehicleDto> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleDto getVehicleById(UUID id) {
        VehicleEntity vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + id));
        return mapToDto(vehicle);
    }

    @Override
    public List<VehicleDto> getAvailableVehiclesWithMinCapacity(Double minCapacity) {
        return vehicleRepository.findByAvailableTrueAndCapacityGreaterThanEqual(minCapacity)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDto> getVehiclesWithDriverByDepot(UUID depotId) {
        return vehicleRepository.findVehiclesWithAssignedDriverByDepot(depotId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean updateAvailability(UUID vehicleId, boolean status) {
        int rowsUpdated = vehicleRepository.updateAvailabilityStatus(vehicleId, status);
        return rowsUpdated > 0;
    }

    @Override
    @Transactional
    public VehicleDto assignDriver(UUID vehicleId, UUID driverId) {
        VehicleEntity vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        DriverEntity driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        vehicle.setDriver(driver);
        return mapToDto(vehicleRepository.save(vehicle));
    }

    private VehicleDto mapToDto(VehicleEntity vehicle) {
        UUID driverId = vehicle.getDriver() != null ? vehicle.getDriver().getId() : null;
        UUID depotId = vehicle.getDepot() != null ? vehicle.getDepot().getId() : null;

        return new VehicleDto(
                vehicle.getId(),
                vehicle.getName(),
                vehicle.getCapacity(),
                vehicle.getAvailable(),
                depotId,
                driverId
        );
    }
}