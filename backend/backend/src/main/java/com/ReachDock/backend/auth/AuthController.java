
package com.ReachDock.backend.auth;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/auth/success")
    public AuthResponse loginSuccess(
            @AuthenticationPrincipal OidcUser oidcUser
    ) {

        User user = userService.findByGoogleSub(
                oidcUser.getSubject()
        );

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getProfilePictureUrl()
        );
    }

    public record AuthResponse(
            UUID id,
            String email,
            String fullName,
            String profilePictureUrl
    ) {}
}