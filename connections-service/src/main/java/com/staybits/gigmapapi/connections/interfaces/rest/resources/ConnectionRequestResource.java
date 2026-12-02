package com.staybits.gigmapapi.connections.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConnectionRequestResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long requesterId,
        @Schema(example = "2") Long targetId,
        @Schema(example = "PENDING") String status,
        @Schema(example = "2026-12-02T10:00:00") String createdAt) {
}
