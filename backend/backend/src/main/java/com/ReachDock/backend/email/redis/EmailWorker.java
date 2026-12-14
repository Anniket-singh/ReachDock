package com.ReachDock.backend.email.redis;

import com.ReachDock.backend.email.delivery.EmailProcessor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
public class EmailWorker {

    private static final Logger log =
            LoggerFactory.getLogger(EmailWorker.class);

    private final StringRedisTemplate redisTemplate;
    private final EmailProcessor emailProcessor;
    private final ThreadPoolTaskExecutor executor;

    private final String streamKey;
    private final String consumerGroup;
    private final String consumerName;

    private final int batchSize;
    private final long pendingIdleSeconds;

    public EmailWorker(
            StringRedisTemplate redisTemplate,
            EmailProcessor emailProcessor,
            @Qualifier("emailWorkerExecutor")
            ThreadPoolTaskExecutor executor,
            @Value("${app.redis.stream-key}") String streamKey,
            @Value("${app.redis.consumer-group}") String consumerGroup,
            @Value("${app.email.worker.batch-size:10}") int batchSize,
            @Value("${app.email.worker.pending-idle-seconds:60}")
            long pendingIdleSeconds
    ) {
        this.redisTemplate = redisTemplate;
        this.emailProcessor = emailProcessor;
        this.executor = executor;
        this.streamKey = streamKey;
        this.consumerGroup = consumerGroup;
        this.batchSize = batchSize;
        this.pendingIdleSeconds = pendingIdleSeconds;

        this.consumerName = "worker-" + UUID.randomUUID();
    }

    @Scheduled(fixedDelayString = "${app.email.worker.fixed-delay:1000}")
    public void consume() {

        recoverPendingMessages();

        List<MapRecord<String, Object, Object>> records =
                redisTemplate.opsForStream().read(
                        Consumer.from(consumerGroup, consumerName),
                        StreamReadOptions.empty().count(batchSize),
                        StreamOffset.create(
                                streamKey,
                                ReadOffset.lastConsumed()
                        )
                );

        if (records == null) {
            return;
        }

        for (MapRecord<String, Object, Object> record : records) {

            try {
                executor.execute(() -> processRecord(record));
            } catch (Exception exception) {
                log.error("Worker executor rejected record {}",
                        record.getId(), exception);
            }
        }
    }

    private void recoverPendingMessages() {

        PendingMessages pending =
                redisTemplate.opsForStream().pending(
                        streamKey,
                        consumerGroup,
                        Range.unbounded(),
                        batchSize
                );

        for (PendingMessage message : pending) {

            if (message.getElapsedTimeSinceLastDelivery()
                    .compareTo(Duration.ofSeconds(pendingIdleSeconds)) < 0) {
                continue;
            }

            List<MapRecord<String, Object, Object>> claimed =
                    redisTemplate.opsForStream().claim(
                            streamKey,
                            consumerGroup,
                            consumerName,
                            Duration.ofSeconds(pendingIdleSeconds),
                            message.getId()
                    );

            if (claimed != null) {
                for (MapRecord<String, Object, Object> record : claimed) {
                    executor.execute(() -> processRecord(record));
                }
            }
        }
    }

    private void processRecord(
            MapRecord<String, Object, Object> record
    ) {

        try {

            Object value = record.getValue().get("emailId");

            UUID emailId = UUID.fromString(value.toString());

            emailProcessor.process(emailId);

            redisTemplate.opsForStream().acknowledge(
                    streamKey,
                    consumerGroup,
                    record.getId()
            );

            log.info("Processed stream record {}", record.getId());

        } catch (Exception exception) {

            log.error(
                    "Processing failed. Record remains pending: {}",
                    record.getId(),
                    exception
            );
        }
    }
}