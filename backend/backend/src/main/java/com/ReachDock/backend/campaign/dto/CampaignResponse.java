
package com.ReachDock.backend.campaign.dto;

import com.ReachDock.backend.campaign.entity.Campaign;
import com.ReachDock.backend.campaign.entity.CampaignStatus;

import java.time.Instant;
import java.util.UUID;

public record CampaignResponse(

        UUID id,
        UUID senderId,
        String name,
        String subject,
        CampaignStatus status,
        Instant scheduledAt,
        int recipientCount,
        Instant createdAt,
        Instant updatedAt

) {

    public static CampaignResponse from(Campaign campaign) {

        return new CampaignResponse(
                campaign.getId(),
                campaign.getSenderId(),
                campaign.getName(),
                campaign.getSubject(),
                campaign.getStatus(),
                campaign.getScheduledAt(),
                campaign.getRecipientCount(),
                campaign.getCreatedAt(),
                campaign.getUpdatedAt()
        );
    }
}
