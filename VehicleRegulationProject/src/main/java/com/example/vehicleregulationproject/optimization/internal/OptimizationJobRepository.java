package com.example.vehicleregulationproject.optimization.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OptimizationJobRepository extends JpaRepository<OptimizationJobEntity, UUID> {
}
