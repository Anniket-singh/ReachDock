package com.ReachDock.backend.email.outbox.publisher;

import com.ReachDock.backend.email.outbox.entity.OutboxEvent;
import com.ReachDock.backend.email.outbox.entity.OutboxStatus;
import com.ReachDock.backend.email.outbox.repository.OutboxEventRepository;
import com.ReachDock.backend.email.outbox.service.OutboxTransactionService;
import com.ReachDock.backend.email.redis.RedisQueueService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepository repository;
    private final OutboxTransactionService transactionService;
    private final RedisQueueService redisQueueService;

    public OutboxPublisher(
            OutboxEventRepository repository,
            OutboxTransactionService transactionService,
            RedisQueueService redisQueueService
    ) {
        this.repository = repository;
        this.transactionService = transactionService;
        this.redisQueueService = redisQueueService;
    }

    @Scheduled(fixedDelayString = "${app.outbox.fixed-delay:1000}")
    public void publishPendingEvents() {

        int released = transactionService.releaseStaleEvents();

        if (released > 0) {
            log.warn("Released {} stale outbox events", released);
        }

        List<OutboxEvent> events =
                repository.findTop100ByStatusOrderByCreatedAtAsc(
                        OutboxStatus.PENDING
                );

        for (OutboxEvent event : events) {
            publish(event);
        }
    }

    private void publish(OutboxEvent event) {

        boolean claimed = transactionService.claim(event.getId());

        if (!claimed) {
            return;
        }

        try {
            redisQueueService.schedule(
                    event.getEmailId(),
                    event.getScheduledAt()
            );

            transactionService.markPublished(event.getId());

            log.info(
                    "Published scheduled email {} to Redis",
                    event.getEmailId()
            );

        } catch (Exception exception) {

            log.error(
                    "Failed to publish outbox event {}",
                    event.getId(),
                    exception
            );

            transactionService.markPending(
                    event.getId(),
                    exception.getMessage()
            );
        }
    }
}