package com.ReachDock.backend.email.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class RedisQueueService {

    private final StringRedisTemplate redisTemplate;
    private final String scheduledKey;
    private final String streamKey;

    public RedisQueueService(
            StringRedisTemplate redisTemplate,
            @Value("${app.redis.scheduled-key}") String scheduledKey,
            @Value("${app.redis.stream-key}") String streamKey
    ) {
        this.redisTemplate = redisTemplate;
        this.scheduledKey = scheduledKey;
        this.streamKey = streamKey;
    }

    public void schedule(UUID emailId, Instant scheduledAt) {

        redisTemplate.opsForZSet().add(
                scheduledKey,
                emailId.toString(),
                scheduledAt.toEpochMilli()
        );
    }

    public Set<ZSetOperations.TypedTuple<String>> getDueEmails(
            Instant now,
            long limit
    ) {
        return redisTemplate.opsForZSet().rangeByScoreWithScores(
                scheduledKey,
                0,
                now.toEpochMilli(),
                0,
                limit
        );
    }

    public void moveToStream(UUID emailId) {

        MapRecord<String, String, String> record =
                StreamRecords.newRecord()
                        .in(streamKey)
                        .ofMap(Map.of(
                                "emailId",
                                emailId.toString()
                        ));

        redisTemplate.opsForStream().add(record);
    }

    public void removeFromScheduled(UUID emailId) {

        redisTemplate.opsForZSet().remove(
                scheduledKey,
                emailId.toString()
        );
    }

    public String getStreamKey() {
        return streamKey;
    }

    public String getScheduledKey() {
        return scheduledKey;
    }
}