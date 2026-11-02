package com.example.vehicleregulationproject.benchmark;

import com.example.vehicleregulationproject.VehicleRegulationProjectApplication;
import com.example.vehicleregulationproject.domain.delivery.DeliveryService;
import org.openjdk.jmh.annotations.*;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class DeliveryBenchmark {

    private ConfigurableApplicationContext context;
    private DeliveryService deliveryService;

    @Setup(Level.Trial)
    public void setup() {
        context = SpringApplication.run(VehicleRegulationProjectApplication.class);
        deliveryService = context.getBean(DeliveryService.class);
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        context.close();
    }

    @Benchmark
    public void benchmarkCriteriaApiSearch() {
        deliveryService.searchDeliveries(null, 100.0, null, null);
    }

    public static void main(String[] args) throws Exception {
        org.openjdk.jmh.Main.main(args);
    }
}