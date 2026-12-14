package com.ReachDock.backend.unit.campaign;

import com.ReachDock.backend.campaign.dto.CreateCampaignRequest;
import com.ReachDock.backend.campaign.entity.CampaignStatus;
import com.ReachDock.backend.campaign.repository.CampaignRepository;
import com.ReachDock.backend.campaign.service.CampaignService;
import com.ReachDock.backend.campaign.service.CsvRecipientService;
import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.outbox.service.OutboxEventService;
import com.ReachDock.backend.email.repository.EmailRepository;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;
import com.ReachDock.backend.sender.repository.SenderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {
    @Mock CampaignRepository campaigns;
    @Mock EmailRepository emails;
    @Mock SenderRepository senders;
    @Mock CsvRecipientService csv;
    @Mock OutboxEventService outbox;

    CampaignService service;
    UUID userId = UUID.randomUUID();
    UUID senderId = UUID.randomUUID();
    Sender sender;

    @BeforeEach
    void setup() {
        service = new CampaignService(campaigns, emails, senders, csv, outbox);
        sender = new Sender(userId, "Sender", "from@example.com", "smtp.test",
                587, "from@example.com", "encrypted", true, false);
        ReflectionTestUtils.setField(sender, "id", senderId);
        sender.updateStatus(SenderStatus.ACTIVE);
        when(senders.findByIdAndUserId(senderId, userId)).thenReturn(Optional.of(sender));
    }

    @Test
    void createsDraftCampaignAndRecipientEmails() {
        when(campaigns.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        when(emails.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateCampaignRequest request = new CreateCampaignRequest(
                senderId, "Launch", "Hello", "Body", null);

        var response = service.createCampaign(userId, request,
                List.of("one@example.com", "two@example.com"));

        assertEquals(CampaignStatus.DRAFT, response.status());
        assertEquals(2, response.recipientCount());
        verify(emails).saveAll(argThat((Iterable<Email> recipients) -> {
            int count = 0;
            for (Email ignored : recipients) {
                count++;
            }
            return count == 2;
        }));
        verify(outbox, never()).recordScheduledEmail(any(Email.class));
    }

    @Test
    void createsScheduledCampaignAndWritesOutboxEvents() {

        when(campaigns.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        when(emails.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        Instant scheduledAt = Instant.now().plusSeconds(600);
        CreateCampaignRequest request = new CreateCampaignRequest(
                senderId, "Launch", "Hello", "Body", scheduledAt);

        service.createCampaign(userId, request, List.of("one@example.com", "two@example.com"));

        verify(outbox, times(2)).recordScheduledEmail(any(Email.class));
    }

    @Test
    void rejectsInactiveSender() {
        sender.updateStatus(SenderStatus.PENDING);
        CreateCampaignRequest request = new CreateCampaignRequest(
                senderId, "Launch", "Hello", "Body", null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.createCampaign(userId, request, List.of("a@example.com")));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verifyNoInteractions(campaigns, emails, outbox);
    }
}
