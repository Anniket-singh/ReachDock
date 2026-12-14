package com.ReachDock.backend.email.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DueEmailMover {

    private final RedisQueueService queueService;
    private final int batchSize;

    public DueEmailMover(
            RedisQueueService queueService,
            @Value("${app.email.worker.batch-size:10}")
            int batchSize
    ) {
        this.queueService = queueService;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelay = 1000)
    public void moveDueEmails() {

        long moved = queueService.moveDueToStream(
                Instant.now(),
                batchSize
        );

        if (moved > 0) {
            System.out.println(
                    "Moved " + moved + " emails to Redis Stream"
            );
        }
    }
}