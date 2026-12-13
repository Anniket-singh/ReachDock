package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EmailDeliveryStateService {

    private final EmailRepository emailRepository;

    public EmailDeliveryStateService(
            EmailRepository emailRepository
    ) {
        this.emailRepository = emailRepository;
    }

    @Transactional
    public void markAsSent(UUID emailId) {

        emailRepository.markEmailAsSent(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.SENT,
                Instant.now()
        );
    }

    @Transactional
    public void markAsFailed(UUID emailId) {

        emailRepository.markEmailAsFailed(
                emailId,
                EmailStatus.SENDING,
                EmailStatus.FAILED
        );
    }
}