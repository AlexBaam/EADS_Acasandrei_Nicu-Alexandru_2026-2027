package com.example.vehicleregulationproject.repository;

import com.example.vehicleregulationproject.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByAvailableTrueAndCapacityGreaterThanEqual(Double capacity);

    @Query("SELECT v FROM Vehicle v JOIN FETCH v.driver d WHERE v.depot.id = :depotId")
    List<Vehicle> findVehiclesWithAssignedDriverByDepot(@Param("depotId") Long depotId);

    @Modifying
    @Transactional
    @Query("UPDATE Vehicle v SET v.available = :status WHERE v.id = :vehicleId")
    int updateAvailabilityStatus(@Param("vehicleId") Long vehicleId, @Param("status") Boolean status);
}