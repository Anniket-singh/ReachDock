package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EmailDeliveryStateService {

    private final EmailRepository repository;

    public EmailDeliveryStateService(EmailRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void markAsSent(UUID emailId) {
        repository.markEmailAsSent(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.SENT,
                Instant.now()
        );
    }

    @Transactional
    public boolean scheduleRetry(
            UUID emailId,
            Instant nextAttempt,
            String error,
            int maxAttempts
    ) {
        return repository.scheduleRetry(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.SCHEDULED,
                nextAttempt,
                error,
                maxAttempts
        ) == 1;
    }

    @Transactional
    public void markAsFailed(UUID emailId, String error) {
        repository.markEmailAsFailed(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.FAILED,
                Instant.now(),
                error
        );
    }

    @Transactional
    public void deferForRateLimit(
            UUID emailId,
            Instant nextAttempt
    ) {
        repository.deferForRateLimit(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.SCHEDULED,
                nextAttempt
        );
    }

    @Transactional
    public int recoverStaleEmails(Instant cutoff) {
        return repository.recoverStaleSending(
                EmailStatus.SENDING,
                EmailStatus.SCHEDULED,
                cutoff,
                Instant.now()
        );
    }
}