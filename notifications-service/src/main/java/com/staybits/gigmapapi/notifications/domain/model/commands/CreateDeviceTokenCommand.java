package com.staybits.gigmapapi.notifications.domain.model.commands;

public record CreateDeviceTokenCommand(Long userId, String token) {
    public CreateDeviceTokenCommand {
        if (userId == null)
            throw new IllegalArgumentException("userId is required");
        if (token == null || token.isBlank())
            throw new IllegalArgumentException("token is required");
    }
}
