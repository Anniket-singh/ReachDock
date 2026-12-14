package com.ReachDock.backend.unit.email;

import com.ReachDock.backend.email.delivery.EmailDeliveryStateService;
import com.ReachDock.backend.email.delivery.EmailRecoveryService;
import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.redis.RedisQueueService;
import com.ReachDock.backend.email.repository.EmailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailRecoveryServiceTest {
    @Mock EmailRepository repository;
    @Mock EmailDeliveryStateService states;
    @Mock RedisQueueService queue;

    @Test
    void recoversStaleRecordsAndRequeuesDueEmails() {
        EmailRecoveryService service = new EmailRecoveryService(repository, states, queue, 120, 50);
        Email email = new Email(UUID.randomUUID(), UUID.randomUUID(),
                "recovery@example.com", "Recovery", "Body");
        UUID id = UUID.randomUUID();
        Instant due = Instant.now().minusSeconds(5);
        ReflectionTestUtils.setField(email, "id", id);
        ReflectionTestUtils.setField(email, "nextAttemptAt", due);

        when(states.recoverStaleEmails(any(Instant.class))).thenReturn(1);
        when(repository.findDueForRecovery(eq(EmailStatus.SCHEDULED),
                any(Instant.class), eq(PageRequest.of(0, 50)))).thenReturn(List.of(email));

        service.recover();

        verify(states).recoverStaleEmails(any(Instant.class));
        verify(queue).schedule(id, due);
    }
}
