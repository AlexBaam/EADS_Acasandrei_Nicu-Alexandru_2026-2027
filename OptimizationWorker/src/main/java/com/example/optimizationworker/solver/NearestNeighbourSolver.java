package com.example.optimizationworker.solver;

import com.example.optimizationworker.messaging.OptimizationRequestedMessage.DeliverySpec;
import com.example.optimizationworker.messaging.OptimizationRequestedMessage.Location;
import com.example.optimizationworker.messaging.OptimizationRequestedMessage.VehicleSpec;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Capacitated Vehicle Routing Problem (CVRP), solved with the GREEDY NEAREST-NEIGHBOUR heuristic.
 *
 * The problem: vehicles with a capacity start and end at one depot; every delivery has a location
 * and a quantity; build routes so that no vehicle carries more than its capacity and the total
 * distance is small. Finding the BEST solution is NP-hard (the number of possible routings grows
 * factorially), so we use a heuristic: fast, simple, usually decent, not optimal.
 *
 * Algorithm:
 *   for each vehicle (largest capacity first):
 *       position = depot, load = 0
 *       repeat:
 *           among the deliveries not served yet that still FIT (load + quantity <= capacity),
 *           pick the one NEAREST to the current position, drive there, add its quantity
 *       until nothing fits any more; drive back to the depot
 *   deliveries left at the end are "unassigned" (not enough capacity in the whole fleet)
 *
 * Greedy = each step takes the locally best choice and never reconsiders it.
 * Complexity: O(V · D²) for V vehicles and D deliveries.
 */
@Component
public class NearestNeighbourSolver {

    /** Called after every delivery placed on a route (Lab 7 Advanced: progress events). */
    @FunctionalInterface
    public interface ProgressListener {
        void onProgress(int placed, int total);
    }

    public SolverResult solve(Location depot, List<VehicleSpec> vehicles, List<DeliverySpec> deliveries) {
        return solve(depot, vehicles, deliveries, (placed, total) -> { });
    }

    public SolverResult solve(Location depot, List<VehicleSpec> vehicles, List<DeliverySpec> deliveries,
                              ProgressListener progress) {
        List<DeliverySpec> remaining = new ArrayList<>(deliveries);
        int total = deliveries.size();
        int placed = 0;

        // Deterministic order: same input -> same output (important for tests and debugging)
        List<VehicleSpec> fleet = vehicles.stream()
                .sorted(Comparator.comparingDouble(VehicleSpec::capacity).reversed()
                        .thenComparing(v -> v.id().toString()))
                .toList();

        List<SolverResult.VehicleRoute> routes = new ArrayList<>();
        double totalKm = 0;

        for (VehicleSpec vehicle : fleet) {
            double lat = depot.latitude(), lon = depot.longitude();
            double load = 0, distance = 0;
            List<UUID> stops = new ArrayList<>();

            while (true) {
                DeliverySpec next = nearestThatFits(lat, lon, vehicle.capacity() - load, remaining);
                if (next == null) {
                    break;
                }
                distance += GeoDistance.km(lat, lon, next.latitude(), next.longitude());
                load += next.quantity();
                stops.add(next.id());
                remaining.remove(next);
                lat = next.latitude();
                lon = next.longitude();
                progress.onProgress(++placed, total);
            }

            if (!stops.isEmpty()) {
                distance += GeoDistance.km(lat, lon, depot.latitude(), depot.longitude()); // back to the depot
                routes.add(new SolverResult.VehicleRoute(vehicle.id(), List.copyOf(stops), load, round(distance)));
                totalKm += distance;
            }
        }

        List<UUID> unassigned = remaining.stream().map(DeliverySpec::id).toList();
        return new SolverResult(List.copyOf(routes), unassigned, round(totalKm));
    }

    private static DeliverySpec nearestThatFits(double lat, double lon, double freeCapacity, List<DeliverySpec> candidates) {
        DeliverySpec best = null;
        double bestDistance = Double.MAX_VALUE;
        for (DeliverySpec d : candidates) {
            if (d.quantity() > freeCapacity) {
                continue;
            }
            double dist = GeoDistance.km(lat, lon, d.latitude(), d.longitude());
            // tie-break on id so the result never depends on list order
            if (dist < bestDistance || (dist == bestDistance && best != null && d.id().compareTo(best.id()) < 0)) {
                best = d;
                bestDistance = dist;
            }
        }
        return best;
    }

    private static double round(double km) {
        return Math.round(km * 1000.0) / 1000.0;
    }
}
