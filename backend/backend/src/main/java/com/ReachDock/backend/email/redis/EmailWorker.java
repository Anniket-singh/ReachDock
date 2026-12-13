package com.ReachDock.backend.email.redis;

import com.ReachDock.backend.email.delivery.EmailProcessor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class EmailWorker {

    private static final Logger log =
            LoggerFactory.getLogger(EmailWorker.class);

    private final StringRedisTemplate redisTemplate;
    private final EmailProcessor emailProcessor;

    private final String streamKey;
    private final String consumerGroup;

    private final String consumerName =
            "worker-" + UUID.randomUUID();

    public EmailWorker(
            StringRedisTemplate redisTemplate,
            EmailProcessor emailProcessor,
            @Value("${app.redis.stream-key}") String streamKey,
            @Value("${app.redis.consumer-group}") String consumerGroup
    ) {
        this.redisTemplate = redisTemplate;
        this.emailProcessor = emailProcessor;
        this.streamKey = streamKey;
        this.consumerGroup = consumerGroup;
    }

    @Scheduled(fixedDelayString = "${app.email.worker.fixed-delay:1000}")
    public void consume() {

        List<MapRecord<String, Object, Object>> records =
                redisTemplate.opsForStream().read(
                        Consumer.from(consumerGroup, consumerName),
                        StreamReadOptions.empty().count(10),
                        StreamOffset.create(
                                streamKey,
                                ReadOffset.lastConsumed()
                        )
                );

        if (records == null || records.isEmpty()) {
            return;
        }

        for (MapRecord<String, Object, Object> record : records) {
            processRecord(record);
        }
    }

    private void processRecord(
            MapRecord<String, Object, Object> record
    ) {

        try {
            Object emailIdValue = record.getValue().get("emailId");

            UUID emailId = UUID.fromString(emailIdValue.toString());

            emailProcessor.process(emailId);

            redisTemplate.opsForStream().acknowledge(
                    streamKey,
                    consumerGroup,
                    record.getId()
            );

            log.info("Processed email {}", emailId);

        } catch (Exception exception) {

            log.error(
                    "Unable to process stream record {}",
                    record.getId(),
                    exception
            );
        }
    }
}