package com.example.vehicleregulationproject.domain.driver;

import java.util.List;
import java.util.UUID;

public interface DriverService {
    List<DriverDto> getAllDrivers();
    DriverDto getDriverById(UUID id);
    DriverDto getDriverByEmail(String email);
    List<DriverDto> getAvailableDrivers();
}