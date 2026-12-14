package com.ReachDock.backend.email.delivery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SenderRateLimiter {

    private final StringRedisTemplate redisTemplate;
    private final long minimumDelay;
    private final long hourlyLimit;

    private static final DefaultRedisScript<Long> SCRIPT =
            new DefaultRedisScript<>("""
                local t = redis.call('TIME')
                local now = t[1] * 1000 + math.floor(t[2] / 1000)

                local minDelay = tonumber(ARGV[1])
                local hourlyLimit = tonumber(ARGV[2])

                local last = redis.call('GET', KEYS[1])

                if last then
                    local nextAllowed = tonumber(last) + minDelay

                    if now < nextAllowed then
                        return nextAllowed - now
                    end
                end

                local bucket = math.floor(now / 3600000)
                local hourKey = KEYS[2] .. bucket

                local count = tonumber(redis.call('GET', hourKey) or '0')

                if hourlyLimit > 0 and count >= hourlyLimit then
                    return ((bucket + 1) * 3600000) - now
                end

                if minDelay > 0 then
                    redis.call('SET', KEYS[1], now, 'PX', minDelay * 2)
                end

                if hourlyLimit > 0 then
                    redis.call('INCR', hourKey)
                    redis.call('EXPIRE', hourKey, 7200)
                end

                return 0
                """, Long.class);

    public SenderRateLimiter(
            StringRedisTemplate redisTemplate,
            @Value("${app.email.rate-limit.minimum-delay-ms:1000}")
            long minimumDelay,
            @Value("${app.email.rate-limit.hourly-limit:500}")
            long hourlyLimit
    ) {
        this.redisTemplate = redisTemplate;
        this.minimumDelay = minimumDelay;
        this.hourlyLimit = hourlyLimit;
    }

    public long reserve(UUID senderId) {

        String prefix = "reachdock:sender:" + senderId;

        Long wait = redisTemplate.execute(
                SCRIPT,
                List.of(
                        prefix + ":last",
                        prefix + ":hour:"
                ),
                String.valueOf(minimumDelay),
                String.valueOf(hourlyLimit)
        );

        return wait == null ? 0 : wait;
    }
}