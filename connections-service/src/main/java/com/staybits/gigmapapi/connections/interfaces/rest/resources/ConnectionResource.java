package com.staybits.gigmapapi.connections.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConnectionResource(
        @Schema(example = "1") Long id,
        @Schema(example = "2") Long connectedUserId,
        @Schema(example = "john_doe") String connectedUsername,
        @Schema(example = "https://example.com/photo.png") String connectedUserImage,
        @Schema(example = "2026-12-02T10:00:00") String createdAt) {
}
