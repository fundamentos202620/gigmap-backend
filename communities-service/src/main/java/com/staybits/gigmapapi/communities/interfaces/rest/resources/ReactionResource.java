package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReactionResource(
        @Schema(example = "1") Long id,
        @Schema(example = "LIKE") String emoji,
        @Schema(example = "2") Long userId,
        @Schema(example = "1") Long threadId,
        @Schema(example = "1") Long commentId) {}
