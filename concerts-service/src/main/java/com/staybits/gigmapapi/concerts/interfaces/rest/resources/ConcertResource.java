package com.staybits.gigmapapi.concerts.interfaces.rest.resources;

import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.UserReference;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConcertResource(
        @Schema(example = "1") Long id,
        @Schema(example = "Rock Night") String name,
        @Schema(example = "2030-11-29T20:00:00") LocalDateTime date,
        @Schema(example = "PUBLICADO") String status,
        @Schema(example = "Rock night in Lima") String description,
        @Schema(example = "https://example.com/concert.png") String image,
        @Schema(example = "ROCK") String genre,
        PlatformResource platform,
        VenueResource venue,
        @Schema(example = "[2, 3]") List<Long> attendees,
        UserReference artist
) {
}
