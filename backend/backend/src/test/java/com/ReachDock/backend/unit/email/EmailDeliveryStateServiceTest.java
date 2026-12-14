package com.ReachDock.backend.unit.email;

import com.ReachDock.backend.email.delivery.EmailDeliveryStateService;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailDeliveryStateServiceTest {
    @Mock EmailRepository repository;
    @InjectMocks EmailDeliveryStateService service;

    @Test
    void marksEmailAsSent() {
        UUID id = UUID.randomUUID();
        service.markAsSent(id);
        verify(repository).markEmailAsSent(eq(id), eq(EmailStatus.SENDING),
                eq(EmailStatus.SENT), any(Instant.class));
    }

    @Test
    void returnsTrueWhenRetryUpdateSucceeds() {
        UUID id = UUID.randomUUID();
        Instant next = Instant.now().plusSeconds(30);
        when(repository.scheduleRetry(id, EmailStatus.SENDING,
                EmailStatus.SCHEDULED, next, "temporary", 5)).thenReturn(1);
        assertTrue(service.scheduleRetry(id, next, "temporary", 5));
    }

    @Test
    void returnsFalseWhenRetryUpdateDoesNotMatch() {
        UUID id = UUID.randomUUID();
        Instant next = Instant.now().plusSeconds(30);
        when(repository.scheduleRetry(id, EmailStatus.SENDING,
                EmailStatus.SCHEDULED, next, "temporary", 5)).thenReturn(0);
        assertFalse(service.scheduleRetry(id, next, "temporary", 5));
    }

    @Test
    void marksFailedAndDefersRateLimitedEmail() {
        UUID id = UUID.randomUUID();
        Instant next = Instant.now().plusSeconds(10);
        service.markAsFailed(id, "permanent");
        service.deferForRateLimit(id, next);
        verify(repository).markEmailAsFailed(eq(id), eq(EmailStatus.SENDING),
                eq(EmailStatus.FAILED), any(Instant.class), eq("permanent"));
        verify(repository).deferForRateLimit(id, EmailStatus.SENDING,
                EmailStatus.SCHEDULED, next);
    }

    @Test
    void returnsNumberOfRecoveredEmails() {
        when(repository.recoverStaleSending(eq(EmailStatus.SENDING),
                eq(EmailStatus.SCHEDULED), any(Instant.class),
                any(Instant.class))).thenReturn(2);
        assertEquals(2, service.recoverStaleEmails(Instant.now()));
    }
}
