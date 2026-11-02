package com.example.vehicleregulationproject.domain.user.driver;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<DriverEntity, UUID> {

    Optional<DriverEntity> findByUserEmail(String email);

    @Query("SELECT d FROM DriverEntity d WHERE d.vehicle IS NULL")
    List<DriverEntity> findAvailableDrivers();
}