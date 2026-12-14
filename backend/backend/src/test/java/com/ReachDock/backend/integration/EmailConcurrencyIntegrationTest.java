package com.ReachDock.backend.integration;

import com.ReachDock.backend.email.delivery.EmailClaimService;
import com.ReachDock.backend.email.entity.Email;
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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(EmailClaimService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class EmailConcurrencyIntegrationTest {

    @Autowired EmailRepository repository;
    @Autowired EmailClaimService claimService;
    @Autowired UserRepository userRepository;
    @Autowired SenderRepository senderRepository;

    @Test
    void onlyOneWorkerWinsConcurrentClaim() throws Exception {

        User user = userRepository.saveAndFlush(
                new User("race-" + System.nanoTime(),
                        "race" + System.nanoTime() + "@example.com",
                        "Race User", null));

        Sender sender = senderRepository.saveAndFlush(
                new Sender(user.getId(), "Race Sender",
                        "race-sender@example.com", "smtp.example.com",
                        587, "race-sender@example.com",
                        "encrypted", true, false));

        Email email = new Email(user.getId(), sender.getId(),
                "race@example.com", "Race test", "Body");

        email.schedule(Instant.now().plusMillis(500));

        email = repository.saveAndFlush(email);

        UUID id = email.getId();

        Thread.sleep(600);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Callable<Boolean> attempt = () -> {
                ready.countDown();
                start.await();
                return claimService.claim(id);
            };

            Future<Boolean> a = executor.submit(attempt);
            Future<Boolean> b = executor.submit(attempt);

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            int wins = (a.get(10, TimeUnit.SECONDS) ? 1 : 0)
                    + (b.get(10, TimeUnit.SECONDS) ? 1 : 0);

            assertEquals(1, wins);

        } finally {
            executor.shutdownNow();
        }
    }
}