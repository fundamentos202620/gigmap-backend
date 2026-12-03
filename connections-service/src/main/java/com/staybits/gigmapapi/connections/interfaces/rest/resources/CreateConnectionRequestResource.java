package com.staybits.gigmapapi.connections.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateConnectionRequestResource(
        @Schema(example = "2") Long targetId) {
}
