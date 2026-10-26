package com.example.vehicleregulationproject.repository;

import com.example.vehicleregulationproject.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByEmail(String email);

    @Query("SELECT d FROM Driver d WHERE d.vehicle IS NULL")
    List<Driver> findAvailableDrivers();
}