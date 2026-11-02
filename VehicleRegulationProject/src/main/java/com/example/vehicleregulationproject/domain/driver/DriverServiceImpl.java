package com.example.vehicleregulationproject.domain.driver;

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
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));
        return mapToDto(driver);
    }

    @Override
    public DriverDto getDriverByEmail(String email) {
        DriverEntity driver = driverRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Driver not found with email: " + email));
        return mapToDto(driver);
    }

    @Override
    public List<DriverDto> getAvailableDrivers() {
        return driverRepository.findAvailableDrivers().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private DriverDto mapToDto(DriverEntity driver) {
        UUID vehicleId = (driver.getVehicle() != null) ? driver.getVehicle().getId() : null;
        return new DriverDto(
                driver.getId(),
                driver.getName(),
                driver.getEmail(),
                driver.getPhone(),
                vehicleId
        );
    }
}