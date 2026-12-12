
package com.ReachDock.backend.campaign.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateCampaignRequest(

        @NotNull
        UUID senderId,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(max = 998)
        String subject,

        @NotBlank
        String body,

        @Future
        Instant scheduledAt

) {
}
