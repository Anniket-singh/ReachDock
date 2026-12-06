
package com.ReachDock.backend.sender.dto;

import com.ReachDock.backend.sender.entity.Sender;
import com.ReachDock.backend.sender.entity.SenderStatus;

import java.time.Instant;
import java.util.UUID;

public record SenderResponse(
        UUID id,
        String displayName,
        String email,
        String smtpHost,
        Integer smtpPort,
        String smtpUsername,
        boolean smtpStarttlsEnabled,
        boolean smtpSslEnabled,
        SenderStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public static SenderResponse from(Sender sender) {
        return new SenderResponse(
                sender.getId(),
                sender.getDisplayName(),
                sender.getEmail(),
                sender.getSmtpHost(),
                sender.getSmtpPort(),
                sender.getSmtpUsername(),
                sender.isSmtpStarttlsEnabled(),
                sender.isSmtpSslEnabled(),
                sender.getStatus(),
                sender.getCreatedAt(),
                sender.getUpdatedAt()
        );
    }
}
