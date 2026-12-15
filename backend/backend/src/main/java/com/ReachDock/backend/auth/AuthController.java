package com.ReachDock.backend.auth;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/auth/success")
    public ResponseEntity<AuthResponse> loginSuccess(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {

        if (oidcUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userService.findByGoogleSub(oidcUser.getSubject());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                new AuthResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getProfilePictureUrl()
                )
        );
    }

    @GetMapping("/api/auth/csrf")
    public Map<String, String> csrf(
            @RequestAttribute("_csrf") CsrfToken csrfToken
    ) {
        return Map.of("token", csrfToken.getToken());
    }

    public record AuthResponse(
            UUID id,
            String email,
            String fullName,
            String profilePictureUrl
    ) {}
}