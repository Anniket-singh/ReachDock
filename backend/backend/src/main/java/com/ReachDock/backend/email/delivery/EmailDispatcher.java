package com.ReachDock.backend.email.delivery;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;
import com.ReachDock.backend.email.repository.EmailRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class EmailDispatcher {

    private static final Logger log =
            LoggerFactory.getLogger(EmailDispatcher.class);

    private final EmailRepository emailRepository;
    private final EmailProcessor emailProcessor;

    public EmailDispatcher(
            EmailRepository emailRepository,
            EmailProcessor emailProcessor
    ) {
        this.emailRepository = emailRepository;
        this.emailProcessor = emailProcessor;
    }

//    @Value("${app.email.dispatcher.batch-size:50}")
//    private int batchSize;

// Temporarily disabled: Redis pipeline is replacing this dispatcher.
// @Scheduled(fixedDelayString =
//         "${app.email.dispatcher.fixed-delay:5000}")
    public void dispatch() {

        List<Email> dueEmails =
                emailRepository
                        .findTop50ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
                                EmailStatus.SCHEDULED,
                                Instant.now()
                        );

        if (dueEmails.isEmpty()) {
            return;
        }

        log.info(
                "Found {} due emails for processing",
                dueEmails.size()
        );

        for (Email email : dueEmails) {

            try {
                emailProcessor.process(email.getId());

            } catch (Exception exception) {

                log.error(
                        "Unexpected error while processing email {}",
                        email.getId(),
                        exception
                );
            }
        }
    }
}