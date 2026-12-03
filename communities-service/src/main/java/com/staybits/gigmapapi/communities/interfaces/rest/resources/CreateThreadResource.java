package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateThreadResource(
        @Schema(example = "Best concert") String title,
        @Schema(example = "See you at the concert!") String content,
        @Schema(example = "https://example.com/image.png") @JsonProperty(required = false) String imageUrl,
        @Schema(example = "1") Long communityId,
        @Schema(example = "2") Long userId) {}
