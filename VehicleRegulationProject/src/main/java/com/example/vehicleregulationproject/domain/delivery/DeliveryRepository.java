package com.example.vehicleregulationproject.domain.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, Long>, DeliveryRepositoryCustom {
    List<DeliveryEntity> findByCustomerId(Long customerId);

    @Query("SELECT COALESCE(SUM(d.quantity), 0.0) FROM DeliveryEntity d")
    Double calculateTotalDemand();
}