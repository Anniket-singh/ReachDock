package com.ReachDock.backend.email.redis;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class DueEmailMover {

    private final RedisQueueService queueService;

    public DueEmailMover(RedisQueueService queueService) {
        this.queueService = queueService;
    }

    @Scheduled(fixedDelay = 1000)
    public void moveDueEmails() {

        Set<ZSetOperations.TypedTuple<String>> dueEmails =
                queueService.getDueEmails(Instant.now(), 100);

        if (dueEmails == null || dueEmails.isEmpty()) {
            return;
        }

        for (ZSetOperations.TypedTuple<String> item : dueEmails) {

            String emailId = item.getValue();

            if (emailId == null) {
                continue;
            }

            UUID id = UUID.fromString(emailId);

            queueService.moveToStream(id);

            queueService.removeFromScheduled(id);
        }
    }
}