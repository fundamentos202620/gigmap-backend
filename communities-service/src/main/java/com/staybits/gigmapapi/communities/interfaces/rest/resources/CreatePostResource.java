package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreatePostResource(
        @Schema(example = "See you at the concert!") String content,
        @Schema(example = "https://example.com/image.png") String imageUrl,
        @Schema(example = "1") Long communityId,
        @Schema(example = "2") Long userId) {
    
}
