package com.ReachDock.backend.integration;

import com.ReachDock.backend.email.redis.RedisQueueService;
import org.junit.jupiter.api.*;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RedisQueueIntegrationTest {
    static LettuceConnectionFactory factory;
    static StringRedisTemplate redis;
    static String zset = "reachdock:test:scheduled:" + UUID.randomUUID();
    static String stream = "reachdock:test:stream:" + UUID.randomUUID();

    @BeforeAll
    static void startRedisClient() {
        factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        redis = new StringRedisTemplate(factory);
        redis.afterPropertiesSet();
    }

    @AfterAll
    static void stopRedisClient() {
        redis.delete(zset);
        redis.delete(stream);
        factory.destroy();
    }

    @Test
    void movesDueEmailFromSortedSetToStream() {
        RedisQueueService queue = new RedisQueueService(redis, zset, stream);
        UUID emailId = UUID.randomUUID();
        queue.schedule(emailId, Instant.now().minusSeconds(5));

        assertEquals(1L, queue.moveDueToStream(Instant.now(), 10));
        assertNull(redis.opsForZSet().score(zset, emailId.toString()));
        assertEquals(1L, redis.opsForStream().size(stream));
    }

    @Test
    void doesNotMoveFutureEmail() {
        RedisQueueService queue = new RedisQueueService(redis, zset, stream);
        UUID emailId = UUID.randomUUID();
        queue.schedule(emailId, Instant.now().plusSeconds(600));

        assertEquals(0L, queue.moveDueToStream(Instant.now(), 10));
        assertNotNull(redis.opsForZSet().score(zset, emailId.toString()));
    }
}
