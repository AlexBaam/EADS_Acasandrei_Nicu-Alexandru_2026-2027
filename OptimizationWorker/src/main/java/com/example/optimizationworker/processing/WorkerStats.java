package com.example.optimizationworker.processing;

import com.example.optimizationworker.messaging.WorkerIdentity;
import org.apache.kafka.common.Metric;
import org.apache.kafka.common.MetricName;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.DoubleBinaryOperator;

/**
 * Lab 7 Advanced – "measure throughput using Kafka metrics".
 *
 * Every worker.metrics.log-interval-ms (30 s) a worker that did something prints one line with:
 *   - its own numbers: jobs received / done / failed, jobs per minute, average solve time,
 *     running threads, peak number of jobs solved in parallel
 *   - the partitions Kafka assigned to it (shows the consumer group splitting the work)
 *   - metrics read from the Kafka client itself:
 *       records-consumed-rate  records/s this consumer reads
 *       records-lag-max        how far behind the newest record it is (0 = keeping up)
 *       fetch-latency-avg      ms per fetch request
 *       record-send-rate       records/s this worker produces (acks, progress, solutions)
 * Compare the lines of 1 worker vs 2 workers under the same load (scripts/load-test.sh).
 */
@Component
public class WorkerStats {

    private static final Logger log = LoggerFactory.getLogger(WorkerStats.class);
    public static final String REQUEST_LISTENER_ID = "optimization-requests";

    private final AtomicLong received = new AtomicLong();
    private final AtomicLong done = new AtomicLong();
    private final AtomicLong failed = new AtomicLong();
    private final AtomicLong totalSolveMillis = new AtomicLong();
    private final AtomicInteger running = new AtomicInteger();
    private final AtomicInteger peakRunning = new AtomicInteger();
    private final long startedAt = System.currentTimeMillis();
    private long lastReportedReceived = -1;

    private final KafkaListenerEndpointRegistry registry;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ThreadPoolTaskExecutor executor;
    private final WorkerIdentity worker;

    public WorkerStats(KafkaListenerEndpointRegistry registry, KafkaTemplate<String, String> kafkaTemplate,
                       @Qualifier("optimizationExecutor") ThreadPoolTaskExecutor executor, WorkerIdentity worker) {
        this.registry = registry;
        this.kafkaTemplate = kafkaTemplate;
        this.executor = executor;
        this.worker = worker;
    }

    public void received() {
        received.incrementAndGet();
    }

    void started() {
        int now = running.incrementAndGet();
        peakRunning.accumulateAndGet(now, Math::max);
    }

    void completed(long millis) {
        done.incrementAndGet();
        totalSolveMillis.addAndGet(millis);
    }

    void failed() {
        failed.incrementAndGet();
    }

    void finished() {
        running.decrementAndGet();
    }

    /** Highest number of jobs that were being solved at the same moment (checked by AsyncProcessingTests). */
    public int peakRunning() {
        return peakRunning.get();
    }

    public long completedCount() {
        return done.get();
    }

    @Scheduled(fixedDelayString = "${worker.metrics.log-interval-ms:30000}",
               initialDelayString = "${worker.metrics.log-interval-ms:30000}")
    public void report() {
        long receivedNow = received.get();
        if (receivedNow == lastReportedReceived && running.get() == 0) {
            return;   // idle and nothing new: keep the log quiet
        }
        lastReportedReceived = receivedNow;

        long doneNow = done.get();
        double minutes = Math.max(1e-9, (System.currentTimeMillis() - startedAt) / 60000.0);
        long avg = doneNow == 0 ? 0 : totalSolveMillis.get() / doneNow;

        MessageListenerContainer container = registry.getListenerContainer(REQUEST_LISTENER_ID);
        Collection<TopicPartition> partitions = container == null ? null : container.getAssignedPartitions();
        List<Map<MetricName, ? extends Metric>> consumerMetrics = container == null
                ? List.of() : List.copyOf(container.metrics().values());

        log.info(String.format(Locale.ROOT,
                "[stats] %s | partitions %s | received %d, done %d, failed %d (%.1f jobs/min) | "
                        + "running %d/%d threads, %d queued, peak parallel %d, avg solve %d ms | "
                        + "kafka: consumed %.2f rec/s, max lag %.0f, fetch latency %.0f ms, sent %.2f rec/s",
                worker.id(), partitions == null ? "[]" : partitions.stream().map(TopicPartition::partition).sorted().toList(),
                receivedNow, doneNow, failed.get(), doneNow / minutes,
                executor.getActiveCount(), executor.getMaxPoolSize(),
                executor.getThreadPoolExecutor().getQueue().size(), peakRunning.get(), avg,
                metric(consumerMetrics, "records-consumed-rate", Double::sum),
                metric(consumerMetrics, "records-lag-max", Math::max),
                metric(consumerMetrics, "fetch-latency-avg", Math::max),
                metric(List.of(kafkaTemplate.metrics()), "record-send-rate", Double::sum)));
    }

    /**
     * Kafka keeps the same metric at several levels (whole client, per topic, per partition, per broker
     * node). We take the client-level one: its only tag is client-id. NaN (no data yet) counts as 0.
     */
    private static double metric(List<? extends Map<MetricName, ? extends Metric>> sources, String name,
                                 DoubleBinaryOperator combine) {
        double result = 0;
        for (Map<MetricName, ? extends Metric> metrics : sources) {
            for (Map.Entry<MetricName, ? extends Metric> entry : metrics.entrySet()) {
                MetricName metricName = entry.getKey();
                if (!metricName.name().equals(name) || metricName.tags().size() != 1) {
                    continue;
                }
                if (entry.getValue().metricValue() instanceof Number number) {
                    double value = number.doubleValue();
                    if (!Double.isNaN(value) && !Double.isInfinite(value)) {
                        result = combine.applyAsDouble(result, value);
                    }
                }
            }
        }
        return result;
    }
}
