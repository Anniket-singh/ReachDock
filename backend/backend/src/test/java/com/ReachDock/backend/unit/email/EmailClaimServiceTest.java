package com.ReachDock.backend.unit.email;

import com.ReachDock.backend.email.delivery.EmailClaimService;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailClaimServiceTest {
    @Mock EmailRepository repository;
    @InjectMocks EmailClaimService service;

    @Test
    void succeedsWhenOneDatabaseRowIsClaimed() {
        UUID id = UUID.randomUUID();
        when(repository.claimEmail(eq(id), eq(EmailStatus.SCHEDULED),
                eq(EmailStatus.SENDING), any())).thenReturn(1);
        assertTrue(service.claim(id));
    }

    @Test
    void failsWhenEmailWasAlreadyClaimed() {
        UUID id = UUID.randomUUID();
        when(repository.claimEmail(eq(id), eq(EmailStatus.SCHEDULED),
                eq(EmailStatus.SENDING), any())).thenReturn(0);
        assertFalse(service.claim(id));
    }
}
