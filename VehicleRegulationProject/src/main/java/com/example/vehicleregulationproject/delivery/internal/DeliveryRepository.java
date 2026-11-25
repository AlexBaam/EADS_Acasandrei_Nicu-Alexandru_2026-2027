package com.example.vehicleregulationproject.delivery.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, UUID>, DeliveryRepositoryCustom {
    List<DeliveryEntity> findByCustomerId(UUID customerId);

    @Query("SELECT COALESCE(SUM(d.quantity), 0.0) FROM DeliveryEntity d")
    Double calculateTotalDemand();

    /** Bulk delete used when the customer module announces that a customer was deleted. */
    @Modifying
    @Query("DELETE FROM DeliveryEntity d WHERE d.customerId = :customerId")
    int deleteAllByCustomerId(@Param("customerId") UUID customerId);
}
