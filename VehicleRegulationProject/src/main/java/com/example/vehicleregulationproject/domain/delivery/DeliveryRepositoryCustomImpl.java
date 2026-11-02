package com.example.vehicleregulationproject.domain.delivery;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DeliveryRepositoryCustomImpl implements DeliveryRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<DeliveryEntity> searchDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DeliveryEntity> query = cb.createQuery(DeliveryEntity.class);
        Root<DeliveryEntity> delivery = query.from(DeliveryEntity.class);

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