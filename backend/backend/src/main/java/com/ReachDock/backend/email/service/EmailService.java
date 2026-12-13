package com.ReachDock.backend.email.service;

import com.ReachDock.backend.email.dto.CreateEmailRequest;
import com.ReachDock.backend.email.dto.EmailResponse;
import com.ReachDock.backend.email.dto.ScheduleEmailRequest;
import com.ReachDock.backend.email.dto.UpdateEmailRequest;
import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.outbox.service.OutboxEventService;
import com.ReachDock.backend.email.repository.EmailRepository;

import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class EmailService {

    private final EmailRepository emailRepository;
    private final SenderRepository senderRepository;
    private final OutboxEventService outboxEventService;

    public EmailService(
            EmailRepository emailRepository,
            SenderRepository senderRepository,
            OutboxEventService outboxEventService
    ) {
        this.emailRepository = emailRepository;
        this.senderRepository = senderRepository;
        this.outboxEventService = outboxEventService;
    }

    // CREATE DRAFT
    @Transactional
    public EmailResponse createEmail(
            UUID userId,
            CreateEmailRequest request
    ) {

        Sender sender = findActiveSender(userId, request.senderId());

        Email email = new Email(
                userId,
                sender.getId(),
                request.recipient().trim().toLowerCase(Locale.ROOT),
                request.subject().trim(),
                request.body()
        );

        return EmailResponse.from(emailRepository.save(email));
    }

    // GET ALL EMAILS
    @Transactional(readOnly = true)
    public List<EmailResponse> getAllEmails(UUID userId) {

        return emailRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(EmailResponse::from)
                .toList();
    }

    // GET ONE EMAIL
    @Transactional(readOnly = true)
    public EmailResponse getEmail(UUID userId, UUID emailId) {

        Email email = findOwnedEmail(userId, emailId);

        return EmailResponse.from(email);
    }

    // UPDATE DRAFT
    @Transactional
    public EmailResponse updateEmail(
            UUID userId,
            UUID emailId,
            UpdateEmailRequest request
    ) {

        Email email = findOwnedEmail(userId, emailId);

        Sender sender = findActiveSender(userId, request.senderId());

        try {
            email.updateContent(
                    sender.getId(),
                    request.recipient().trim().toLowerCase(Locale.ROOT),
                    request.subject().trim(),
                    request.body()
            );
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        return EmailResponse.from(emailRepository.save(email));
    }

    // SCHEDULE EMAIL
    @Transactional
    public EmailResponse scheduleEmail(
            UUID userId,
            UUID emailId,
            ScheduleEmailRequest request
    ) {

        Email email = findOwnedEmail(userId, emailId);

        try {
            email.schedule(request.scheduledAt());
        } catch (IllegalStateException | IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        Email savedEmail = emailRepository.save(email);

        outboxEventService.recordScheduledEmail(savedEmail);

        return EmailResponse.from(savedEmail);
    }

    // CANCEL SCHEDULED EMAIL
    @Transactional
    public EmailResponse cancelEmail(UUID userId, UUID emailId) {

        Email email = findOwnedEmail(userId, emailId);

        try {
            email.cancel();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        return EmailResponse.from(emailRepository.save(email));
    }

    // DELETE DRAFT OR CANCELLED EMAIL
    @Transactional
    public void deleteEmail(UUID userId, UUID emailId) {

        Email email = findOwnedEmail(userId, emailId);

        if (email.getStatus() != EmailStatus.DRAFT
                && email.getStatus() != EmailStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft or cancelled emails can be deleted"
            );
        }

        emailRepository.delete(email);
    }

    private Email findOwnedEmail(UUID userId, UUID emailId) {

        return emailRepository
                .findByIdAndUserId(emailId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Email not found"
                ));
    }

    private Sender findActiveSender(UUID userId, UUID senderId) {

        Sender sender = senderRepository
                .findByIdAndUserId(senderId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender account not found"
                ));

        if (sender.getStatus() != SenderStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sender account must be verified before composing emails"
            );
        }

        return sender;
    }
}
