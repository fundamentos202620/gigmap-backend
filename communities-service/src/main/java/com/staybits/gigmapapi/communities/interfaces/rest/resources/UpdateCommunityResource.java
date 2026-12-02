package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateCommunityResource(
        @Schema(example = "Rock Fans Peru") String name,
        @Schema(example = "https://example.com/community.png") String image,
        @Schema(example = "Community for rock fans in Peru") String description,
        @Schema(example = "ROCK") String genre) {
    
}
