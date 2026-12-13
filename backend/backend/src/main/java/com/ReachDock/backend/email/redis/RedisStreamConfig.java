package com.ReachDock.backend.email.redis;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.RedisSystemException;

@Configuration
public class RedisStreamConfig {

    private static final Logger log =
            LoggerFactory.getLogger(RedisStreamConfig.class);

    private final StringRedisTemplate redisTemplate;
    private final String streamKey;
    private final String consumerGroup;

    public RedisStreamConfig(
            StringRedisTemplate redisTemplate,
            @Value("${app.redis.stream-key}") String streamKey,
            @Value("${app.redis.consumer-group}") String consumerGroup
    ) {
        this.redisTemplate = redisTemplate;
        this.streamKey = streamKey;
        this.consumerGroup = consumerGroup;
    }

    @PostConstruct
    public void createConsumerGroup() {

        try {
            redisTemplate.opsForStream().createGroup(
                    streamKey,
                    ReadOffset.from("0-0"),
                    consumerGroup
            );

            log.info(
                    "Redis consumer group '{}' created for stream '{}'",
                    consumerGroup,
                    streamKey
            );

        } catch (RedisSystemException exception) {

            if (isGroupAlreadyExists(exception)) {

                log.info(
                        "Redis consumer group '{}' already exists. Skipping creation.",
                        consumerGroup
                );

                return;
            }

            throw exception;
        }
    }

    private boolean isGroupAlreadyExists(Throwable exception) {

        Throwable current = exception;

        while (current != null) {

            if (current.getMessage() != null &&
                    current.getMessage().contains("BUSYGROUP")) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}