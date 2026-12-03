package com.staybits.gigmapapi.communities.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdatePostResource(
        @Schema(example = "See you at the concert!") String content,
        @Schema(example = "https://example.com/community.png") String image) {
    
}
