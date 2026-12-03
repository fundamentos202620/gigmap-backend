package com.staybits.gigmapapi.analytics.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateAnalyticsEventResource(
        @Schema(example = "ARTIST_FOLLOWED") String eventType,
        @Schema(example = "1") Long userId,
        @Schema(example = "artistId=2") String metadata) {
    public CreateAnalyticsEventResource {
        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
    }
}
