package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record CommunityResource(
        @Schema(example = "1") Long id,
        @Schema(example = "Rock Fans Peru") String name,
        @Schema(example = "Community for rock fans in Peru") String description,
        @Schema(example = "https://example.com/community.png") String image,
        @Schema(example = "ROCK") String genre,
        @Schema(example = "[1, 2]") List<Long> posts,
        @Schema(example = "[2, 3]") List<Long> members) {
}
