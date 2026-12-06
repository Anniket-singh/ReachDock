
package com.ReachDock.backend.sender.controller;

import com.ReachDock.backend.sender.dto.CreateSenderRequest;
import com.ReachDock.backend.sender.dto.SenderResponse;
import com.ReachDock.backend.sender.dto.SenderVerificationResponse;
import com.ReachDock.backend.sender.service.SenderService;
import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/senders")
public class SenderController {

    private final SenderService senderService;
    private final UserService userService;

    public SenderController(
            SenderService senderService,
            UserService userService
    ) {
        this.senderService = senderService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<SenderResponse> createSender(
            @AuthenticationPrincipal OidcUser oidcUser,
            @Valid @RequestBody CreateSenderRequest request
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        SenderResponse response =
                senderService.createSender(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SenderResponse>> getAllSenders(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                senderService.getAllSenders(userId)
        );
    }

    @GetMapping("/{senderId}")
    public ResponseEntity<SenderResponse> getSender(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID senderId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        return ResponseEntity.ok(
                senderService.getSender(userId, senderId)
        );
    }

    @DeleteMapping("/{senderId}")
    public ResponseEntity<Void> deleteSender(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID senderId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        senderService.deleteSender(userId, senderId);

        return ResponseEntity.noContent().build();
    }

    private UUID getAuthenticatedUserId(OidcUser oidcUser) {

        User user = userService
                .findByGoogleSub(oidcUser.getSubject());

        if (user == null) {
            throw new IllegalStateException(
                    "Authenticated user does not exist locally"
            );
        }

        return user.getId();
    }


    @PostMapping("/{senderId}/verify")
    public ResponseEntity<SenderVerificationResponse> verifySender(
            @AuthenticationPrincipal OidcUser oidcUser,
            @PathVariable UUID senderId
    ) {

        UUID userId = getAuthenticatedUserId(oidcUser);

        SenderVerificationResponse response =
                senderService.verifySender(userId, senderId);

        return ResponseEntity.ok(response);
    }
}
