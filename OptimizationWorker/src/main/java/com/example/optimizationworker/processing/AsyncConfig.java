package com.example.optimizationworker.processing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Lab 7 Advanced – "asynchronous method invocation ... subject to a configured thread-pool limit".
 *
 * The thread pool that runs the optimizations (@Async("optimizationExecutor")):
 *   - pool-size threads solve at the same time (core = max, so the pool never grows)
 *   - SolverSlots allows at most pool-size + max-waiting jobs in the worker at once;
 *     when that is reached the Kafka listener WAITS (back-pressure) and the remaining
 *     requests stay safely in Kafka, where another worker instance can take them.
 *   - queue capacity = max-waiting + pool-size: a little headroom, because a slot is released
 *     a moment before the thread that held it is back in the pool.
 *   - on shutdown, running jobs are allowed to finish (up to 30 s).
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "optimizationExecutor")
    ThreadPoolTaskExecutor optimizationExecutor(@Value("${worker.async.pool-size}") int poolSize,
                                                @Value("${worker.async.max-waiting}") int maxWaiting) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(poolSize);
        executor.setMaxPoolSize(poolSize);
        executor.setQueueCapacity(maxWaiting + poolSize);
        executor.setThreadNamePrefix("solver-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
