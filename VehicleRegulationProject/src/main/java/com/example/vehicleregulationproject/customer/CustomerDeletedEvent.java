package com.example.vehicleregulationproject.customer;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event: a business FACT, named in the past tense, that already happened.
 * Published by the customer module (the owner of customers) when a customer is deleted.
 * It is part of the module's public API, so other modules may listen to it.
 * It carries only identifiers and plain values, never entities.
 */
public record CustomerDeletedEvent(UUID customerId, Instant occurredAt) {

    public CustomerDeletedEvent(UUID customerId) {
        this(customerId, Instant.now());
    }
}
