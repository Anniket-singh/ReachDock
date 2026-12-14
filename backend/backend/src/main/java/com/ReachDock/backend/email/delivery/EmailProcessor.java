package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.redis.RedisQueueService;
import com.ReachDock.backend.email.repository.EmailRepository;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailParseException;
import org.springframework.stereotype.Service;

import java.time.Instant;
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
    private final SenderRateLimiter rateLimiter;
    private final RedisQueueService queueService;

    private final int maxAttempts;
    private final long initialDelay;
    private final long maxDelay;
    private final double multiplier;

    public EmailProcessor(
            EmailClaimService claimService,
            EmailRepository emailRepository,
            SenderRepository senderRepository,
            SmtpMailService smtpMailService,
            EmailDeliveryStateService stateService,
            SenderRateLimiter rateLimiter,
            RedisQueueService queueService,
            @Value("${app.email.retry.max-attempts:5}") int maxAttempts,
            @Value("${app.email.retry.initial-delay-seconds:30}") long initialDelay,
            @Value("${app.email.retry.max-delay-seconds:900}") long maxDelay,
            @Value("${app.email.retry.multiplier:2}") double multiplier
    ) {
        this.claimService = claimService;
        this.emailRepository = emailRepository;
        this.senderRepository = senderRepository;
        this.smtpMailService = smtpMailService;
        this.stateService = stateService;
        this.rateLimiter = rateLimiter;
        this.queueService = queueService;
        this.maxAttempts = maxAttempts;
        this.initialDelay = initialDelay;
        this.maxDelay = maxDelay;
        this.multiplier = multiplier;
    }

    public void process(UUID emailId) {

        if (!claimService.claim(emailId)) {
            return;
        }

        Email email = emailRepository.findById(emailId)
                .orElseThrow(() ->
                        new IllegalStateException("Email not found"));

        try {

            Sender sender = senderRepository.findById(email.getSenderId())
                    .orElseThrow(() ->
                            new IllegalStateException("Sender not found"));

            if (!sender.getUserId().equals(email.getUserId())) {
                throw new IllegalStateException(
                        "Email and sender ownership mismatch");
            }

            if (sender.getStatus() != SenderStatus.ACTIVE) {
                throw new IllegalStateException("Sender is not active");
            }

            long wait = rateLimiter.reserve(sender.getId());

            if (wait > 0) {

                Instant nextAttempt = Instant.now().plusMillis(wait);

                stateService.deferForRateLimit(
                        emailId,
                        nextAttempt
                );

                queueService.schedule(emailId, nextAttempt);

                return;
            }

            smtpMailService.send(
                    sender,
                    email.getRecipient(),
                    email.getSubject(),
                    email.getBody()
            );

            stateService.markAsSent(emailId);

            log.info("Email sent: {}", emailId);

        } catch (Exception exception) {

            handleFailure(email, exception);
        }
    }

    private void handleFailure(
            Email email,
            Exception exception
    ) {

        String error = exception.getMessage() == null
                ? exception.getClass().getSimpleName()
                : exception.getMessage();

        if (error.length() > 4000) {
            error = error.substring(0, 4000);
        }

        boolean permanent =
                exception instanceof IllegalStateException
                        || exception instanceof MailAuthenticationException
                        || exception instanceof MailParseException;

        if (!permanent && email.getAttempts() < maxAttempts) {

            long delay = calculateDelay(email.getAttempts());

            Instant nextAttempt = Instant.now().plusSeconds(delay);

            boolean scheduled = stateService.scheduleRetry(
                    email.getId(),
                    nextAttempt,
                    error,
                    maxAttempts
            );

            if (scheduled) {

                // PostgreSQL is updated first.
                // Reconciliation repairs Redis if this fails.
                queueService.schedule(email.getId(), nextAttempt);

                log.warn(
                        "Retry scheduled for email {} at {}",
                        email.getId(),
                        nextAttempt
                );

                return;
            }
        }

        stateService.markAsFailed(email.getId(), error);

        log.error(
                "Email permanently failed: {}. Reason: {}",
                email.getId(),
                error
        );
    }

    private long calculateDelay(int attempts) {

        double delay = initialDelay *
                Math.pow(multiplier, Math.max(0, attempts - 1));

        return Math.min((long) delay, maxDelay);
    }
}