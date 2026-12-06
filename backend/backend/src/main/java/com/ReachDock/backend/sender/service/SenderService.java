
package com.ReachDock.backend.sender.service;

import com.ReachDock.backend.sender.dto.CreateSenderRequest;
import com.ReachDock.backend.sender.dto.SenderResponse;
import com.ReachDock.backend.sender.dto.SenderVerificationResponse;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;
import jakarta.mail.MessagingException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class SenderService {

    private final SenderRepository senderRepository;
    private final SmtpCredentialEncryptionService encryptionService;
    private final SmtpVerificationService smtpVerificationService;

    public SenderService(
            SenderRepository senderRepository,
            SmtpCredentialEncryptionService encryptionService,
            SmtpVerificationService smtpVerificationService
    ) {
        this.senderRepository = senderRepository;
        this.encryptionService = encryptionService;
        this.smtpVerificationService = smtpVerificationService;
    }

    @Transactional
    public SenderResponse createSender(
            UUID userId,
            CreateSenderRequest request
    ) {

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.smtpStarttlsEnabled() && request.smtpSslEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "STARTTLS and SSL cannot both be enabled"
            );
        }

        if (senderRepository.existsByUserIdAndEmailIgnoreCase(
                userId,
                normalizedEmail
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sender email already exists"
            );
        }

        String encryptedPassword =
                encryptionService.encrypt(request.smtpPassword());

        Sender sender = new Sender(
                userId,
                request.displayName().trim(),
                normalizedEmail,
                request.smtpHost().trim(),
                request.smtpPort(),
                request.smtpUsername().trim(),
                encryptedPassword,
                request.smtpStarttlsEnabled(),
                request.smtpSslEnabled()
        );

        Sender savedSender = senderRepository.save(sender);

        return SenderResponse.from(savedSender);
    }

    @Transactional(readOnly = true)
    public List<SenderResponse> getAllSenders(UUID userId) {

        return senderRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(SenderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SenderResponse getSender(UUID userId, UUID senderId) {

        Sender sender = findOwnedSender(userId, senderId);

        return SenderResponse.from(sender);
    }

    @Transactional
    public void deleteSender(UUID userId, UUID senderId) {

        Sender sender = findOwnedSender(userId, senderId);

        senderRepository.delete(sender);
    }

    private Sender findOwnedSender(UUID userId, UUID senderId) {

        return senderRepository
                .findByIdAndUserId(senderId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender account not found"
                ));
    }


    public SenderVerificationResponse verifySender(
            UUID userId,
            UUID senderId
    ) {

        Sender sender = findOwnedSender(userId, senderId);

        try {

            smtpVerificationService.verifyConnection(sender);

            sender.updateStatus(SenderStatus.ACTIVE);

            senderRepository.save(sender);

            return new SenderVerificationResponse(
                    sender.getId(),
                    sender.getStatus(),
                    "SMTP connection verified successfully"
            );

        } catch (
                MessagingException |
                IllegalArgumentException |
                IllegalStateException exception
        ) {

            sender.updateStatus(SenderStatus.ERROR);

            senderRepository.save(sender);

            return new SenderVerificationResponse(
                    sender.getId(),
                    sender.getStatus(),
                    "SMTP verification failed. Check your credentials and connection settings."
            );
        }
    }
}