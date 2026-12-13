package com.ReachDock.backend.email.outbox.service;

import com.ReachDock.backend.email.outbox.entity.OutboxEvent;
import com.ReachDock.backend.email.outbox.entity.OutboxStatus;
import com.ReachDock.backend.email.outbox.repository.OutboxEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OutboxTransactionService {

    private final OutboxEventRepository repository;

    public OutboxTransactionService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public boolean claim(UUID eventId) {

        return repository.claim(
                eventId,
                OutboxStatus.PENDING,
                OutboxStatus.PROCESSING,
                Instant.now()
        ) == 1;
    }

    @Transactional
    public void markPublished(UUID eventId) {

        OutboxEvent event = repository.findById(eventId)
                .orElseThrow();

        if (event.getStatus() != OutboxStatus.PROCESSING) {
            return;
        }

        event.markPublished();
    }

    @Transactional
    public void markPending(UUID eventId, String error) {

        repository.findById(eventId).ifPresent(event -> {
            if (event.getStatus() == OutboxStatus.PROCESSING) {
                event.markPending(error);
            }
        });
    }

    @Transactional
    public int releaseStaleEvents() {

        return repository.releaseStaleEvents(
                OutboxStatus.PROCESSING,
                OutboxStatus.PENDING,
                Instant.now().minusSeconds(60)
        );
    }
}