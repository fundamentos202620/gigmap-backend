package com.staybits.gigmapapi.notifications.interfaces.internal;

import io.swagger.v3.oas.annotations.media.Schema;

public record NewPostNotificationRequest(
        @Schema(example = "1") Long postId,
        @Schema(example = "Hola a todos") String postContent,
        @Schema(example = "Rock Fans") String communityName,
        @Schema(example = "ana") String username,
        @Schema(example = "1") Long userId) {
}
