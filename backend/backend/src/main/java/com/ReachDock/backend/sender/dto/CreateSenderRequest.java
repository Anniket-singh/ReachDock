
package com.ReachDock.backend.sender.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSenderRequest(

        @NotBlank
        @Size(max = 100)
        String displayName,

        @NotBlank
        @Email
        @Size(max = 320)
        String email,

        @NotBlank
        @Size(max = 255)
        String smtpHost,

        @NotNull
        @Min(1)
        @Max(65535)
        Integer smtpPort,

        @NotBlank
        @Size(max = 320)
        String smtpUsername,

        @NotBlank
        @Size(max = 1000)
        String smtpPassword,

        boolean smtpStarttlsEnabled,

        boolean smtpSslEnabled

) {
}
