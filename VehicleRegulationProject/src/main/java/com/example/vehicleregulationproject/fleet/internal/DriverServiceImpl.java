package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.fleet.DriverDto;
import com.example.vehicleregulationproject.fleet.DriverService;
import com.example.vehicleregulationproject.fleet.UpdateDriverRequest;

import com.example.vehicleregulationproject.shared.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;

    public DriverServiceImpl(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Override
    public List<DriverDto> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public DriverDto getDriverById(UUID id) {
        DriverEntity driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        return mapToDto(driver);
    }

    @Override
    public DriverDto getDriverByEmail(String email) {
        DriverEntity driver = driverRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with email: " + email));
        return mapToDto(driver);
    }

    @Override
    public List<DriverDto> getAvailableDrivers() {
        return driverRepository.findAvailableDrivers().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DriverDto updateDriver(UUID id, UpdateDriverRequest request) {
        DriverEntity driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));

        driver.getUser().setName(request.name());
        driver.getUser().setPhone(request.phone());

        return mapToDto(driverRepository.save(driver));
    }

    @Override
    @Transactional
    public void deleteDriver(UUID id) {
        DriverEntity driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));

        if (driver.getVehicle() != null) {
            driver.getVehicle().setDriver(null);
        }

        driverRepository.delete(driver);
    }

    private DriverDto mapToDto(DriverEntity driver) {
        UUID vehicleId = (driver.getVehicle() != null) ? driver.getVehicle().getId() : null;

        return new DriverDto(
                driver.getId(),
                driver.getUser().getName(),
                driver.getUser().getEmail(),
                driver.getUser().getPhone(),
                vehicleId
        );
    }
}