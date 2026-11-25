package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.shared.ResourceNotFoundException;

import com.example.vehicleregulationproject.fleet.CreateVehicleRequest;
import com.example.vehicleregulationproject.fleet.UpdateVehicleRequest;
import com.example.vehicleregulationproject.fleet.VehicleDto;
import com.example.vehicleregulationproject.fleet.VehicleService;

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
    private final DepotRepository depotRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              DriverRepository driverRepository,
                              DepotRepository depotRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.depotRepository = depotRepository;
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
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return mapToDto(vehicle);
    }

    @Override
    public VehicleDto getVehicleByDriverId(UUID driverId) {
        VehicleEntity vehicle = vehicleRepository.findByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("No vehicle assigned to driver with id: " + driverId));
        return mapToDto(vehicle);
    }

    @Override
    @Transactional
    public VehicleDto createVehicle(CreateVehicleRequest request) {
        DepotEntity depot = depotRepository.findById(request.depotId())
                .orElseThrow(() -> new ResourceNotFoundException("Depot not found with id: " + request.depotId()));

        VehicleEntity vehicle = new VehicleEntity(request.name(), request.capacity(), depot);
        return mapToDto(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public VehicleDto updateVehicle(UUID id, UpdateVehicleRequest request) {
        VehicleEntity vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        vehicle.setName(request.name());
        vehicle.setCapacity(request.capacity());
        if (request.available() != null) {
            vehicle.setAvailable(request.available());
        }

        return mapToDto(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional
    public void deleteVehicle(UUID id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }
        vehicleRepository.deleteById(id);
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
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        DriverEntity driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));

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