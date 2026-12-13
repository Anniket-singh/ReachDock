package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EmailClaimService {

    private final EmailRepository emailRepository;

    public EmailClaimService(EmailRepository emailRepository) {
        this.emailRepository = emailRepository;
    }

    @Transactional
    public boolean claim(UUID emailId) {

        Instant now = Instant.now();

        int updatedRows = emailRepository.claimEmail(
                emailId,
                EmailStatus.SCHEDULED,
                EmailStatus.SENDING,
                now
        );

        return updatedRows == 1;
    }
}