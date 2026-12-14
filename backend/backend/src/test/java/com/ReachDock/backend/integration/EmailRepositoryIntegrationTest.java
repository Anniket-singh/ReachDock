package com.ReachDock.backend.integration;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;
import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.repository.SenderRepository;
import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.repository.UserRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmailRepositoryIntegrationTest {

    @Autowired EmailRepository repository;
    @Autowired UserRepository userRepository;
    @Autowired SenderRepository senderRepository;
    @Autowired EntityManager entityManager;

    private Email createEmail() {
        User user = userRepository.saveAndFlush(
                new User("test-" + System.nanoTime(),
                        "test" + System.nanoTime() + "@example.com",
                        "Test User", null));

        Sender sender = senderRepository.saveAndFlush(
                new Sender(user.getId(), "Test Sender",
                        "sender@example.com", "smtp.example.com",
                        587, "sender@example.com", "encrypted",
                        true, false));

        Email email = new Email(user.getId(), sender.getId(),
                "recipient@example.com", "Test subject", "Test body");

        email.schedule(Instant.now().plusMillis(300));

        return repository.saveAndFlush(email);
    }

    @Test
    void claimsDueEmailAndIncrementsAttemptCount() throws InterruptedException {
        Email email = createEmail();

        Thread.sleep(400);

        int changed = repository.claimEmail(
                email.getId(), EmailStatus.SCHEDULED,
                EmailStatus.SENDING, Instant.now());

        entityManager.clear();

        Email stored = repository.findById(email.getId()).orElseThrow();

        assertEquals(1, changed);
        assertEquals(EmailStatus.SENDING, stored.getStatus());
        assertEquals(1, stored.getAttempts());
    }

    @Test
    void cannotClaimSameEmailTwice() throws InterruptedException {
        Email email = createEmail();

        Thread.sleep(400);

        assertEquals(1, repository.claimEmail(
                email.getId(), EmailStatus.SCHEDULED,
                EmailStatus.SENDING, Instant.now()));

        assertEquals(0, repository.claimEmail(
                email.getId(), EmailStatus.SCHEDULED,
                EmailStatus.SENDING, Instant.now()));
    }
}