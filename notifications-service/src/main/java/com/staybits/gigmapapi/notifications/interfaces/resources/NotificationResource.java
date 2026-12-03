package com.staybits.gigmapapi.notifications.interfaces.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record NotificationResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long userId,
        @Schema(example = "Nueva interacción") String title,
        @Schema(example = "ana le dio like a tu publicación") String body,
        @Schema(example = "2026-12-02T10:00:00") LocalDateTime createdAt,
        @Schema(example = "2026-12-02T10:05:00") LocalDateTime readAt) {}