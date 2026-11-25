package com.example.vehicleregulationproject;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Lab 8 architecture test. It does NOT start Spring and needs NO database:
 * it only analyses the compiled classes.
 *
 * verify() fails the build if:
 *  - two modules depend on each other (directly or through others): a cycle,
 *  - a module uses a type from another module's internal package (anything below its root package),
 *  - a module uses a module that is not in its allowedDependencies.
 */
class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(VehicleRegulationProjectApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }

    @Test
    void printsModules() {
        // Prints every module with its public API and its dependencies; read it in the test output.
        modules.forEach(System.out::println);
    }
}
