package com.example.optimizationworker.solver;

import com.example.optimizationworker.messaging.OptimizationRequestedMessage.DeliverySpec;
import com.example.optimizationworker.messaging.OptimizationRequestedMessage.Location;
import com.example.optimizationworker.messaging.OptimizationRequestedMessage.VehicleSpec;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Plain unit test, no Spring, no Kafka. Points lie on the equator (latitude 0), where
 * 0.01 degrees of longitude = 1.112 km, so distances are easy to check by hand.
 */
class NearestNeighbourSolverTest {

    private static final double KM_PER_0_01_DEG = 1.11195; // 2πR/36000 with R = 6371 km
    private final NearestNeighbourSolver solver = new NearestNeighbourSolver();
    private final Location depot = new Location(0, 0);

    @Test
    void visitsNearestFirstAndRespectsCapacity() {
        DeliverySpec a = delivery(0.01, 4);
        DeliverySpec b = delivery(0.02, 4);
        DeliverySpec c = delivery(0.03, 4);
        VehicleSpec big = new VehicleSpec(UUID.randomUUID(), "big", 10);
        VehicleSpec small = new VehicleSpec(UUID.randomUUID(), "small", 5);

        // given in "wrong" order on purpose: the solver must not depend on input order
        SolverResult result = solver.solve(depot, List.of(small, big), List.of(c, a, b));

        assertThat(result.routes()).hasSize(2);
        SolverResult.VehicleRoute first = result.routes().get(0);
        assertThat(first.vehicleId()).isEqualTo(big.id());              // largest vehicle goes first
        assertThat(first.deliveryIds()).containsExactly(a.id(), b.id()); // a is nearest, then b; c no longer fits (8+4 > 10)
        assertThat(first.load()).isEqualTo(8);
        assertThat(first.distanceKm()).isCloseTo(4 * KM_PER_0_01_DEG, within(0.01)); // 0 -> .01 -> .02 -> 0

        SolverResult.VehicleRoute second = result.routes().get(1);
        assertThat(second.vehicleId()).isEqualTo(small.id());
        assertThat(second.deliveryIds()).containsExactly(c.id());
        assertThat(second.distanceKm()).isCloseTo(6 * KM_PER_0_01_DEG, within(0.01)); // 0 -> .03 -> 0

        assertThat(result.unassignedDeliveryIds()).isEmpty();
        assertThat(result.totalDistanceKm()).isCloseTo(10 * KM_PER_0_01_DEG, within(0.01));
    }

    @Test
    void deliveryLargerThanEveryVehicleIsUnassigned() {
        DeliverySpec tooBig = delivery(0.01, 50);
        DeliverySpec ok = delivery(0.02, 5);
        VehicleSpec van = new VehicleSpec(UUID.randomUUID(), "van", 20);

        SolverResult result = solver.solve(depot, List.of(van), List.of(tooBig, ok));

        assertThat(result.routes()).hasSize(1);
        assertThat(result.routes().get(0).deliveryIds()).containsExactly(ok.id());
        assertThat(result.unassignedDeliveryIds()).containsExactly(tooBig.id());
    }

    @Test
    void unusedVehiclesGetNoRoute() {
        VehicleSpec v1 = new VehicleSpec(UUID.randomUUID(), "v1", 100);
        VehicleSpec v2 = new VehicleSpec(UUID.randomUUID(), "v2", 100);

        SolverResult result = solver.solve(depot, List.of(v1, v2), List.of(delivery(0.01, 1)));

        assertThat(result.routes()).hasSize(1);
    }

    private static DeliverySpec delivery(double longitude, double quantity) {
        return new DeliverySpec(UUID.randomUUID(), UUID.randomUUID(), 0, longitude, quantity);
    }
}
