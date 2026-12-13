package com.ReachDock.backend.email.outbox.service;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.outbox.entity.OutboxEvent;
import com.ReachDock.backend.email.outbox.repository.OutboxEventRepository;

import org.springframework.stereotype.Service;

@Service
public class OutboxEventService {

    private final OutboxEventRepository repository;

    public OutboxEventService(OutboxEventRepository repository) {
        this.repository = repository;
    }

    public void recordScheduledEmail(Email email) {

        if (email.getScheduledAt() == null) {
            throw new IllegalArgumentException(
                    "Scheduled email must have a scheduled time"
            );
        }

        repository.save(
                new OutboxEvent(
                        email.getId(),
                        email.getScheduledAt()
                )
        );
    }
}