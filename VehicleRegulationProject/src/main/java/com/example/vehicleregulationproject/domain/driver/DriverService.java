package com.example.vehicleregulationproject.domain.driver;

import java.util.List;

public interface DriverService {
    List<DriverDto> getAllDrivers();
    DriverDto getDriverById(Long id);
    DriverDto getDriverByEmail(String email);
    List<DriverDto> getAvailableDrivers();
}