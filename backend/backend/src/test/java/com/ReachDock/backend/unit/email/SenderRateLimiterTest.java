package com.ReachDock.backend.unit.email;

import com.ReachDock.backend.email.delivery.SenderRateLimiter;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SenderRateLimiterTest {
    @Test
    void enforcesMinimumDelayForSameSender() {
        LettuceConnectionFactory factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        StringRedisTemplate redis = new StringRedisTemplate(factory);
        redis.afterPropertiesSet();

        UUID senderId = UUID.randomUUID();
        try {
            SenderRateLimiter limiter = new SenderRateLimiter(redis, 1500, 0);
            assertEquals(0L, limiter.reserve(senderId));
            assertTrue(limiter.reserve(senderId) > 0L);
        } finally {
            redis.delete("reachdock:sender:" + senderId + ":last");
            factory.destroy();
        }
    }
}
