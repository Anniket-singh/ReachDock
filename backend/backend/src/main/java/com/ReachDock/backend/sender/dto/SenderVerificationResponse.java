package com.ReachDock.backend.sender.dto;

import com.ReachDock.backend.sender.entity.SenderStatus;

import java.util.UUID;

public record SenderVerificationResponse(
        UUID senderId,
        SenderStatus status,
        String message
) {
}
