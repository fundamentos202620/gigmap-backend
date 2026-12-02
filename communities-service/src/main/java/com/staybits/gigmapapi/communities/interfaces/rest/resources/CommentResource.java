package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CommentResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long threadId,
        @Schema(example = "2") Long userId,
        @Schema(example = "john_doe") String userName,
        @Schema(example = "See you at the concert!") String content,
        @Schema(example = "2026-12-02T10:00:00") String createdAt) {}
