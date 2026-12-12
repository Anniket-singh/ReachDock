
package com.ReachDock.backend.email.dto;

import com.ReachDock.backend.email.entity.Email;
import com.ReachDock.backend.email.entity.EmailStatus;

import java.time.Instant;
import java.util.UUID;

public record EmailResponse(
        UUID id,
        UUID senderId,
        UUID campaignId,
        String recipient,
        String subject,
        String body,
        Instant scheduledAt,
        EmailStatus status,
        int attempts,
        Instant sentAt,
        Instant createdAt,
        Instant updatedAt
) {

    public static EmailResponse from(Email email) {
        return new EmailResponse(
                email.getId(),
                email.getSenderId(),
                email.getCampaignId(),
                email.getRecipient(),
                email.getSubject(),
                email.getBody(),
                email.getScheduledAt(),
                email.getStatus(),
                email.getAttempts(),
                email.getSentAt(),
                email.getCreatedAt(),
                email.getUpdatedAt()
        );
    }
}
