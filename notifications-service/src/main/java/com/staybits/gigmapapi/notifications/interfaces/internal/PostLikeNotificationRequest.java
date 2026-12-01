package com.staybits.gigmapapi.notifications.interfaces.internal;

public record PostLikeNotificationRequest(
        Long authorId,
        String likerUsername,
        Long postId) {
}
