package com.staybits.gigmapapi.analytics.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import com.staybits.gigmapapi.analytics.domain.model.valueobjects.AnalyticsEventType;
import java.time.LocalDateTime;

public record AnalyticsEventResource(
        @Schema(example = "1") Long id,
        @Schema(example = "ARTIST_FOLLOWED") AnalyticsEventType eventType,
        @Schema(example = "1") Long userId,
        @Schema(example = "artistId=2") String metadata,
        @Schema(example = "2026-12-02T10:00:00") LocalDateTime createdAt) {
}
