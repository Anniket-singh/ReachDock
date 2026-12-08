package com.ReachDock.backend.email.controller;

import com.ReachDock.backend.email.dto.CreateEmailRequest;
import com.ReachDock.backend.email.dto.EmailResponse;
import com.ReachDock.backend.email.dto.ScheduleEmailRequest;
import com.ReachDock.backend.email.dto.UpdateEmailRequest;
import com.ReachDock.backend.email.service.EmailService;
import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;
    private final UserService userService;

    public EmailController(
            EmailService emailService,
            UserService userService
    ) {
        this.emailService = emailService;
        this.userService = userService;
    }

    // CREATE DRAFT
    @PostMapping
    public ResponseEntity<EmailResponse> createEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @Valid @RequestBody CreateEmailRequest request
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        EmailResponse response =
                emailService.createEmail(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<EmailResponse>> getAllEmails(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                emailService.getAllEmails(userId)
        );
    }

    // GET ONE
    @GetMapping("/{emailId}")
    public ResponseEntity<EmailResponse> getEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID emailId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                emailService.getEmail(userId, emailId)
        );
    }

    // UPDATE DRAFT
    @PutMapping("/{emailId}")
    public ResponseEntity<EmailResponse> updateEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID emailId,
            @Valid @RequestBody UpdateEmailRequest request
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                emailService.updateEmail(userId, emailId, request)
        );
    }

    // SCHEDULE
    @PostMapping("/{emailId}/schedule")
    public ResponseEntity<EmailResponse> scheduleEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID emailId,
            @Valid @RequestBody ScheduleEmailRequest request
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                emailService.scheduleEmail(userId, emailId, request)
        );
    }

    // CANCEL
    @PostMapping("/{emailId}/cancel")
    public ResponseEntity<EmailResponse> cancelEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID emailId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                emailService.cancelEmail(userId, emailId)
        );
    }

    // DELETE
    @DeleteMapping("/{emailId}")
    public ResponseEntity<Void> deleteEmail(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID emailId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        emailService.deleteEmail(userId, emailId);

        return ResponseEntity.noContent().build();
    }

    private UUID getAuthenticatedUserId(OidcUser oidcUser) {

        if (oidcUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        User user = userService.findByGoogleSub(
                oidcUser.getSubject()
        );

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user not found"
            );
        }

        return user.getId();
    }
}
