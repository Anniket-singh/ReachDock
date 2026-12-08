
package com.ReachDock.backend.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateEmailRequest(

        @NotNull
        UUID senderId,

        @NotBlank
        @Email
        @Size(max = 320)
        String recipient,

        @NotBlank
        @Size(max = 998)
        String subject,

        @NotBlank
        String body

) {
}
