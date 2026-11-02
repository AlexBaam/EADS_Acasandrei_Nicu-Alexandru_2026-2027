package com.example.vehicleregulationproject.domain.depot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepotRepository extends JpaRepository<DepotEntity, Long> {
    Optional<DepotEntity> findByName(String name);
}