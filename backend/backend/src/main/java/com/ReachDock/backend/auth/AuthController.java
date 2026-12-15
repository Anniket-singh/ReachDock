package com.ReachDock.backend.auth;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .<AuthResponse>build();
        }

        User user = userService.findByGoogleSub(oidcUser.getSubject());

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .<AuthResponse>build();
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
}