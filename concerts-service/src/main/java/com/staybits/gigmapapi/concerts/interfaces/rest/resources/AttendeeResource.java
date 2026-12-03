package com.staybits.gigmapapi.concerts.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record AttendeeResource(
        @Schema(example = "1") Long concertId,
        @Schema(example = "2") Long userId
) {
    public AttendeeResource {
        if (concertId == null || concertId <= 0) {
            throw new IllegalArgumentException("concertId must be greater than 0");
        }
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be greater than 0");
        }
    }
}
