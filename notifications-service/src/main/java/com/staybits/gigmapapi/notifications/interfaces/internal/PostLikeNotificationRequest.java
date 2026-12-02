package com.staybits.gigmapapi.notifications.interfaces.internal;

import io.swagger.v3.oas.annotations.media.Schema;

public record PostLikeNotificationRequest(
        @Schema(example = "1") Long authorId,
        @Schema(example = "luis") String likerUsername,
        @Schema(example = "1") Long postId) {
}
