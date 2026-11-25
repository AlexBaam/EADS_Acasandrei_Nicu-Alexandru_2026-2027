package com.example.vehicleregulationproject.fleet.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, UUID> {

    List<VehicleEntity> findByAvailableTrueAndCapacityGreaterThanEqual(Double capacity);

    Optional<VehicleEntity> findByDriverId(UUID driverId); // <-- Added for driver lookup

    @Query("SELECT v FROM VehicleEntity v JOIN FETCH v.driver d WHERE v.depot.id = :depotId")
    List<VehicleEntity> findVehiclesWithAssignedDriverByDepot(@Param("depotId") UUID depotId);

    @Modifying
    @Query("UPDATE VehicleEntity v SET v.available = :status WHERE v.id = :vehicleId")
    int updateAvailabilityStatus(@Param("vehicleId") UUID vehicleId, @Param("status") Boolean status);
}