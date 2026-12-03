package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateReactionResource(
        @Schema(example = "1") Long threadId,
        @Schema(example = "1") Long commentId,
        @Schema(example = "2") Long userId,
        @Schema(example = "LIKE") String emoji) {}
