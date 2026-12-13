package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.repository.EmailRepository;

import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EmailProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(EmailProcessor.class);

    private final EmailClaimService claimService;
    private final EmailRepository emailRepository;
    private final SenderRepository senderRepository;
    private final SmtpMailService smtpMailService;
    private final EmailDeliveryStateService stateService;

    public EmailProcessor(
            EmailClaimService claimService,
            EmailRepository emailRepository,
            SenderRepository senderRepository,
            SmtpMailService smtpMailService,
            EmailDeliveryStateService stateService
    ) {
        this.claimService = claimService;
        this.emailRepository = emailRepository;
        this.senderRepository = senderRepository;
        this.smtpMailService = smtpMailService;
        this.stateService = stateService;
    }

    public void process(UUID emailId) {

        boolean claimed = claimService.claim(emailId);

        if (!claimed) {
            return;
        }

        try {

            Email email = emailRepository.findById(emailId)
                    .orElseThrow(() ->
                            new IllegalStateException("Email not found")
                    );

            Sender sender = senderRepository.findById(email.getSenderId())
                    .orElseThrow(() ->
                            new IllegalStateException("Sender not found")
                    );

            if (!sender.getUserId().equals(email.getUserId())) {
                throw new IllegalStateException(
                        "Email and sender ownership mismatch"
                );
            }

            if (sender.getStatus() != SenderStatus.ACTIVE) {
                throw new IllegalStateException(
                        "Sender is not active"
                );
            }

            smtpMailService.send(
                    sender,
                    email.getRecipient(),
                    email.getSubject(),
                    email.getBody()
            );

            stateService.markAsSent(emailId);

            log.info(
                    "Email successfully accepted by SMTP server. Email ID: {}",
                    emailId
            );

        } catch (Exception exception) {

            stateService.markAsFailed(emailId);

            log.error(
                    "Email delivery failed. Email ID: {}. Reason: {}",
                    emailId,
                    exception.getMessage()
            );
        }
    }
}