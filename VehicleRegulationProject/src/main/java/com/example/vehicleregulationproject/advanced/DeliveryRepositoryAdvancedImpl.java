package com.example.vehicleregulationproject.advanced;

import com.example.vehicleregulationproject.entity.Delivery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

@Repository
public class DeliveryRepositoryAdvancedImpl implements DeliveryRepositoryAdvanced{
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Delivery> searchDeliveries(Long customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Delivery> query = cb.createQuery(Delivery.class);
        Root<Delivery> delivery = query.from(Delivery.class);

        List<Predicate> predicates = new ArrayList<>();

        if (customerId != null) {
            predicates.add(cb.equal(delivery.get("customer").get("id"), customerId));
        }
        if (minQuantity != null) {
            predicates.add(cb.greaterThanOrEqualTo(delivery.get("quantity"), minQuantity));
        }
        if (fromDate != null) {
            predicates.add(cb.greaterThanOrEqualTo(delivery.get("timestamp"), fromDate));
        }
        if (toDate != null) {
            predicates.add(cb.lessThanOrEqualTo(delivery.get("timestamp"), toDate));
        }

        query.where(cb.and(predicates.toArray(new Predicate[0])));
        return entityManager.createQuery(query).getResultList();
    }
}
