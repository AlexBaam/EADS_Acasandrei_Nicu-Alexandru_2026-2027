package com.example.vehicleregulationproject.delivery;

import com.example.vehicleregulationproject.customer.CustomerDeletedEvent;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.delivery.internal.DeliveryEntity;
import com.example.vehicleregulationproject.delivery.internal.DeliveryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lab 8: boots ONLY the delivery module (plus shared infrastructure such as JPA),
 * not the whole application. Its package (…delivery) tells Modulith which module to start.
 *
 * The customer module is NOT started, so its public API is replaced by a mock.
 * This proves the module can be tested in isolation, and shows exactly what it needs from outside.
 *
 * Needs the dev PostgreSQL database running (JPA + Flyway are started).
 */
@ApplicationModuleTest
class DeliveryModuleTests {

    @MockitoBean
    CustomerService customerService;

    @Autowired
    DeliveryRepository deliveryRepository;

    @Test
    void deletesDeliveriesWhenCustomerIsDeleted(Scenario scenario) {
        UUID customerId = UUID.randomUUID();
        deliveryRepository.save(new DeliveryEntity(customerId, 5.0, "test delivery 1"));
        deliveryRepository.save(new DeliveryEntity(customerId, 7.5, "test delivery 2"));
        assertThat(deliveryRepository.findByCustomerId(customerId)).hasSize(2);

        // Publish the customer module's event inside a transaction, as the real code does,
        // then wait until the asynchronous listener has removed the deliveries.
        scenario.publish(new CustomerDeletedEvent(customerId))
                .andWaitForStateChange(() -> deliveryRepository.findByCustomerId(customerId), List::isEmpty)
                .andVerify(remaining -> assertThat(remaining).isEmpty());
    }
}
