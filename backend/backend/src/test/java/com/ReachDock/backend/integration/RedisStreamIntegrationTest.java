package com.ReachDock.backend.integration;

import org.junit.jupiter.api.*;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RedisStreamIntegrationTest {
    static LettuceConnectionFactory factory;
    static StringRedisTemplate redis;
    static String stream = "reachdock:test:consumer:" + UUID.randomUUID();
    static String group = "reachdock-test-group";

    @BeforeAll
    static void startRedisClient() {
        factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        redis = new StringRedisTemplate(factory);
        redis.afterPropertiesSet();
    }

    @AfterAll
    static void stopRedisClient() {
        redis.delete(stream);
        factory.destroy();
    }

    @Test
    void consumerReadsAndAcknowledgesMessage() {
        redis.opsForStream().add(StreamRecords.newRecord().in(stream)
                .ofMap(Map.of("emailId", UUID.randomUUID().toString())));
        redis.opsForStream().createGroup(stream, ReadOffset.from("0-0"), group);

        List<MapRecord<String, Object, Object>> records = redis.opsForStream().read(
                Consumer.from(group, "test-consumer"),
                StreamReadOptions.empty().count(1),
                StreamOffset.create(stream, ReadOffset.lastConsumed()));

        assertNotNull(records);
        assertEquals(1, records.size());
        assertEquals(1L, redis.opsForStream().acknowledge(
                stream, group, records.get(0).getId()));
    }
}
