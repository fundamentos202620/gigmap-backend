package com.staybits.gigmapapi.notifications.interfaces.internal;

public record NewPostNotificationRequest(
        Long postId,
        String postContent,
        String communityName,
        String username,
        Long userId) {
}
