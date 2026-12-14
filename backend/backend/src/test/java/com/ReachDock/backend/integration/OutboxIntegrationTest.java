package com.ReachDock.backend.integration;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.outbox.entity.OutboxEvent;
import com.ReachDock.backend.email.outbox.entity.OutboxStatus;
import com.ReachDock.backend.email.outbox.repository.OutboxEventRepository;
import com.ReachDock.backend.email.outbox.service.OutboxEventService;
import com.ReachDock.backend.email.repository.EmailRepository;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.repository.SenderRepository;
import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(OutboxEventService.class)
class OutboxIntegrationTest {

    @Autowired EmailRepository emails;
    @Autowired OutboxEventRepository outbox;
    @Autowired OutboxEventService outboxService;
    @Autowired UserRepository userRepository;
    @Autowired SenderRepository senderRepository;

    private Email createEmail() {

        User user = userRepository.saveAndFlush(
                new User("outbox-" + System.nanoTime(),
                        "outbox" + System.nanoTime() + "@example.com",
                        "Outbox User", null));

        Sender sender = senderRepository.saveAndFlush(
                new Sender(user.getId(), "Outbox Sender",
                        "outbox-sender@example.com", "smtp.example.com",
                        587, "outbox-sender@example.com",
                        "encrypted", true, false));

        Email email = new Email(user.getId(), sender.getId(),
                "outbox@example.com", "Outbox test", "Body");

        email.schedule(Instant.now().plusSeconds(600));

        return emails.saveAndFlush(email);
    }

    @Test
    void scheduledEmailCreatesPendingOutboxEvent() {

        Email email = createEmail();

        outboxService.recordScheduledEmail(email);

        assertTrue(
                outbox.findTop100ByStatusOrderByCreatedAtAsc(
                                OutboxStatus.PENDING)
                        .stream()
                        .anyMatch(event ->
                                event.getEmailId().equals(email.getId()))
        );
    }

    @Test
    void pendingEventCanBeClaimedOnlyOnce() {

        Email email = createEmail();

        OutboxEvent event = outbox.saveAndFlush(
                new OutboxEvent(email.getId(),
                        Instant.now().plusSeconds(600)));

        assertEquals(1, outbox.claim(
                event.getId(),
                OutboxStatus.PENDING,
                OutboxStatus.PROCESSING,
                Instant.now()));

        assertEquals(0, outbox.claim(
                event.getId(),
                OutboxStatus.PENDING,
                OutboxStatus.PROCESSING,
                Instant.now()));
    }
}