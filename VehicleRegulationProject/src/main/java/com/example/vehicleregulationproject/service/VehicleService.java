package com.example.vehicleregulationproject.service;

import com.example.vehicleregulationproject.entity.Driver;
import com.example.vehicleregulationproject.entity.Vehicle;
import com.example.vehicleregulationproject.repository.VehicleRepository;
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
    public Vehicle save(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    public List<Vehicle> findAvailableWithMinCapacity(Double minCapacity) {
        return vehicleRepository.findByAvailableTrueAndCapacityGreaterThanEqual(minCapacity);
    }

    public List<Vehicle> findVehiclesWithDriverByDepot(Long depotId) {
        return vehicleRepository.findVehiclesWithAssignedDriverByDepot(depotId);
    }

    @Transactional
    public boolean updateAvailability(Long vehicleId, boolean status) {
        int rowsUpdated = vehicleRepository.updateAvailabilityStatus(vehicleId, status);
        return rowsUpdated > 0;
    }

    @Transactional
    public Vehicle assignDriver(Vehicle vehicle, Driver driver) {
        vehicle.setDriver(driver);
        return vehicleRepository.save(vehicle);
    }
}