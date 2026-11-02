package com.example.vehicleregulationproject.domain.depot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepotRepository extends JpaRepository<DepotEntity, UUID> {
    Optional<DepotEntity> findByName(String name);
}