package com.ReachDock.backend.auth;

import java.util.UUID;

public record AuthResponse(
        UUID id,
        String email,
        String fullName,
        String profilePictureUrl
) {}