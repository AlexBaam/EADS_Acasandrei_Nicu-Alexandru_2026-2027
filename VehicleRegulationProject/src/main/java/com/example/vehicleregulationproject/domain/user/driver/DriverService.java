package com.example.vehicleregulationproject.domain.user.driver;

import java.util.List;
import java.util.UUID;

public interface DriverService {
    List<DriverDto> getAllDrivers();
    DriverDto getDriverById(UUID id);
    DriverDto getDriverByEmail(String email);
    List<DriverDto> getAvailableDrivers();

    DriverDto updateDriver(UUID id, UpdateDriverRequest request);
    void deleteDriver(UUID id);
}