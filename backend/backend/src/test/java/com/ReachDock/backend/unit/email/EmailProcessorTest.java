package com.ReachDock.backend.unit.email;

import com.ReachDock.backend.email.delivery.*;
import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.redis.RedisQueueService;
import com.ReachDock.backend.email.repository.EmailRepository;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailProcessorTest {
    @Mock EmailClaimService claim;
    @Mock EmailRepository emails;
    @Mock SenderRepository senders;
    @Mock SmtpMailService smtp;
    @Mock EmailDeliveryStateService states;
    @Mock SenderRateLimiter limiter;
    @Mock RedisQueueService queue;

    EmailProcessor processor;
    UUID emailId = UUID.randomUUID();
    UUID senderId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    Email email;
    Sender sender;

    @BeforeEach
    void setup() {
        processor = new EmailProcessor(claim, emails, senders, smtp, states,
                limiter, queue, 5, 30, 900, 2);
        email = new Email(userId, senderId, "to@example.com", "Subject", "Body");
        ReflectionTestUtils.setField(email, "id", emailId);
        ReflectionTestUtils.setField(email, "attempts", 1);
        sender = new Sender(userId, "Sender", "from@example.com", "smtp.example.com",
                587, "from@example.com", "encrypted", true, false);
        ReflectionTestUtils.setField(sender, "id", senderId);
        sender.updateStatus(SenderStatus.ACTIVE);
    }

    @Test
    void skipsEmailIfClaimFails() {
        when(claim.claim(emailId)).thenReturn(false);
        processor.process(emailId);
        verifyNoInteractions(emails, senders, smtp, limiter, states, queue);
    }

    @Test
    void sendsEmailAndMarksSent() throws Exception {
        when(claim.claim(emailId)).thenReturn(true);
        when(emails.findById(emailId)).thenReturn(Optional.of(email));
        when(senders.findById(senderId)).thenReturn(Optional.of(sender));
        when(limiter.reserve(senderId)).thenReturn(0L);

        processor.process(emailId);

        verify(smtp).send(sender, "to@example.com", "Subject", "Body");
        verify(states).markAsSent(emailId);
    }

    @Test
    void defersEmailWhenRateLimited() {
        when(claim.claim(emailId)).thenReturn(true);
        when(emails.findById(emailId)).thenReturn(Optional.of(email));
        when(senders.findById(senderId)).thenReturn(Optional.of(sender));
        when(limiter.reserve(senderId)).thenReturn(1200L);

        processor.process(emailId);

        verify(states).deferForRateLimit(eq(emailId), any(Instant.class));
        verify(queue).schedule(eq(emailId), any(Instant.class));
        verifyNoInteractions(smtp);
    }

    @Test
    void schedulesRetryForTemporarySmtpFailure() throws Exception {
        when(claim.claim(emailId)).thenReturn(true);
        when(emails.findById(emailId)).thenReturn(Optional.of(email));
        when(senders.findById(senderId)).thenReturn(Optional.of(sender));
        when(limiter.reserve(senderId)).thenReturn(0L);
        doThrow(new RuntimeException("SMTP unavailable")).when(smtp)
                .send(sender, "to@example.com", "Subject", "Body");
        when(states.scheduleRetry(eq(emailId), any(Instant.class),
                eq("SMTP unavailable"), eq(5))).thenReturn(true);

        processor.process(emailId);

        verify(states).scheduleRetry(eq(emailId), any(Instant.class),
                eq("SMTP unavailable"), eq(5));
        verify(queue).schedule(eq(emailId), any(Instant.class));
    }

    @Test
    void marksAuthenticationFailureAsPermanent() throws Exception {
        when(claim.claim(emailId)).thenReturn(true);
        when(emails.findById(emailId)).thenReturn(Optional.of(email));
        when(senders.findById(senderId)).thenReturn(Optional.of(sender));
        when(limiter.reserve(senderId)).thenReturn(0L);
        doThrow(new MailAuthenticationException("Bad credentials")).when(smtp)
                .send(sender, "to@example.com", "Subject", "Body");

        processor.process(emailId);

        verify(states).markAsFailed(emailId, "Bad credentials");
        verify(states, never()).scheduleRetry(any(), any(), anyString(), anyInt());
    }

    @Test
    void marksMissingSenderAsPermanentFailure() {
        when(claim.claim(emailId)).thenReturn(true);
        when(emails.findById(emailId)).thenReturn(Optional.of(email));
        when(senders.findById(senderId)).thenReturn(Optional.empty());

        processor.process(emailId);

        verify(states).markAsFailed(emailId, "Sender not found");
        verifyNoInteractions(smtp);
    }
}
