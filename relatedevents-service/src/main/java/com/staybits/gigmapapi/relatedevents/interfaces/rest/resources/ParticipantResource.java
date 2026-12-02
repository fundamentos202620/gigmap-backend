package com.staybits.gigmapapi.relatedevents.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ParticipantResource(
        @Schema(example = "1") Long relatedEventId,
        @Schema(example = "3") Long userId
) {
    public ParticipantResource {
        if (relatedEventId == null || relatedEventId <= 0) {
            throw new IllegalArgumentException("relatedEventId must be greater than 0");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be greater than 0");
        }
    }
}
