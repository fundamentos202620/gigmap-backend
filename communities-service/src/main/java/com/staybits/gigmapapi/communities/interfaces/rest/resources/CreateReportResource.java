package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonAlias;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateReportResource(
        Long threadId,
        Long commentId,
        @Schema(example = "2") @JsonAlias("userId") Long reporterId,
        @Schema(example = "Spam") String reason) {}
