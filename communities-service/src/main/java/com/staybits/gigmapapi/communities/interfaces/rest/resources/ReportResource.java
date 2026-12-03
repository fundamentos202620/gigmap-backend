package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReportResource(
        @Schema(example = "1") Long id,
        @Schema(example = "Spam") String reason,
        @Schema(example = "1") Long threadId,
        @Schema(example = "1") Long commentId,
        @Schema(example = "2") Long reporterId,
        @Schema(example = "PENDING") String status,
        @Schema(example = "Wed Dec 02 10:00:00 GMT 2026") String createdAt) {}
