package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateCommentResource(
        @Schema(example = "1") Long threadId,
        @Schema(example = "2") Long userId,
        @Schema(example = "See you at the concert!") String content) {}
