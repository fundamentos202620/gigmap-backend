package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record ThreadResource(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long communityId,
        @Schema(example = "2") Long userId,
        @Schema(example = "Best concert") String title,
        @Schema(example = "See you at the concert!") String content,
        @Schema(example = "https://example.com/community.png") String image,
        @Schema(example = "[2, 3]") List<Long> likes,
        @Schema(example = "0") int commentCount) {}
