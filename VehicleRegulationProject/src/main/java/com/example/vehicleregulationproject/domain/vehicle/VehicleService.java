package com.example.vehicleregulationproject.domain.vehicle;

import com.example.vehicleregulationproject.domain.driver.DriverEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public VehicleEntity save(VehicleEntity vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<VehicleEntity> findAll() {
        return vehicleRepository.findAll();
    }

    public Optional<VehicleEntity> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    public List<VehicleEntity> findAvailableWithMinCapacity(Double minCapacity) {
        return vehicleRepository.findByAvailableTrueAndCapacityGreaterThanEqual(minCapacity);
    }

    public List<VehicleEntity> findVehiclesWithDriverByDepot(Long depotId) {
        return vehicleRepository.findVehiclesWithAssignedDriverByDepot(depotId);
    }

    @Transactional
    public boolean updateAvailability(Long vehicleId, boolean status) {
        int rowsUpdated = vehicleRepository.updateAvailabilityStatus(vehicleId, status);
        return rowsUpdated > 0;
    }

    @Transactional
    public VehicleEntity assignDriver(VehicleEntity vehicle, DriverEntity driver) {
        vehicle.setDriver(driver);
        return vehicleRepository.save(vehicle);
    }
}