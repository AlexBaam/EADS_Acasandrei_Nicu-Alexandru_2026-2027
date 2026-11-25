package com.example.vehicleregulationproject.delivery.internal;

import com.example.vehicleregulationproject.customer.CustomerDeletedEvent;
import com.example.vehicleregulationproject.delivery.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Reacts to a business fact published by ANOTHER module.
 *
 * @ApplicationModuleListener = @TransactionalEventListener + @Async + @Transactional(REQUIRES_NEW):
 *  - it runs only AFTER the customer's transaction has committed (no reaction to a rollback),
 *  - in a background thread (the customer's DELETE request does not wait for it),
 *  - in its own new transaction.
 * The customer module does not know this listener exists: it only announces what happened.
 */
@Component
public class CustomerDeletedListener {

    private static final Logger log = LoggerFactory.getLogger(CustomerDeletedListener.class);

    private final DeliveryService deliveryService;

    public CustomerDeletedListener(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @ApplicationModuleListener
    public void on(CustomerDeletedEvent event) {
        int removed = deliveryService.deleteAllForCustomer(event.customerId());
        log.info("Customer {} was deleted -> removed {} deliveries", event.customerId(), removed);
    }
}
