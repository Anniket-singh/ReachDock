package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.redis.RedisQueueService;
import com.ReachDock.backend.email.repository.EmailRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class EmailRecoveryService {

    private final EmailRepository emailRepository;
    private final EmailDeliveryStateService stateService;
    private final RedisQueueService queueService;

    private final long lockTimeoutSeconds;
    private final int batchSize;

    public EmailRecoveryService(
            EmailRepository emailRepository,
            EmailDeliveryStateService stateService,
            RedisQueueService queueService,
            @Value("${app.email.recovery.lock-timeout-seconds:120}")
            long lockTimeoutSeconds,
            @Value("${app.email.recovery.batch-size:100}")
            int batchSize
    ) {
        this.emailRepository = emailRepository;
        this.stateService = stateService;
        this.queueService = queueService;
        this.lockTimeoutSeconds = lockTimeoutSeconds;
        this.batchSize = batchSize;
    }

    @Scheduled(
            fixedDelayString = "${app.email.recovery.fixed-delay:30000}"
    )
    public void recover() {

        Instant now = Instant.now();

        int recovered = stateService.recoverStaleEmails(
                now.minusSeconds(lockTimeoutSeconds)
        );

        if (recovered > 0) {
            System.out.println(
                    "Recovered stuck emails: " + recovered
            );
        }

        List<Email> dueEmails =
                emailRepository.findDueForRecovery(
                        EmailStatus.SCHEDULED,
                        now,
                        PageRequest.of(0, batchSize)
                );

        for (Email email : dueEmails) {

            queueService.schedule(
                    email.getId(),
                    email.getNextAttemptAt() != null
                            ? email.getNextAttemptAt()
                            : email.getScheduledAt()
            );
        }
    }
}