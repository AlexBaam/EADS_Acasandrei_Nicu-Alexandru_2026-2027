package com.example.vehicleregulationproject.repository;

import com.example.vehicleregulationproject.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByCustomerId(Long customerId);

    @Query("SELECT COALESCE(SUM(d.quantity), 0.0) FROM Delivery d")
    Double calculateTotalDemand();

    List<Delivery> findByQuantityGreaterThan(Double quantity);
}