
package com.ReachDock.backend.email.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ScheduleEmailRequest(

        @NotNull
        @Future
        Instant scheduledAt

) {
}
