package com.example.vehicleregulationproject.domain.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, UUID>, DeliveryRepositoryCustom {
    List<DeliveryEntity> findByCustomerId(UUID customerId);

    @Query("SELECT COALESCE(SUM(d.quantity), 0.0) FROM DeliveryEntity d")
    Double calculateTotalDemand();
}