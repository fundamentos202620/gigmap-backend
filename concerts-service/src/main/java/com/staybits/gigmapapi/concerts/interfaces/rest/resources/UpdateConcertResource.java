package com.staybits.gigmapapi.concerts.interfaces.rest.resources;


import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateConcertResource(
        @Schema(example = "1") Long id,
        @Schema(example = "Rock Night") String title,
        @Schema(example = "Rock night in Lima") String description,
        @Schema(example = "https://example.com/concert.png") String imageUrl,
        @Schema(example = "2030-11-29T20:00:00") LocalDateTime date,
        VenueResource venue,
        @Schema(example = "PUBLICADO") String status
) {
    public UpdateConcertResource {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("id must be greater than 0");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title cannot be null or blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description cannot be null or blank");
        }
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new IllegalArgumentException("imageUrl cannot be null or blank");
        }
        if (date == null) {
            throw new IllegalArgumentException("date cannot be null");
        }
        if (date.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("date cannot be in the past");
        }
        if (venue == null || venue.name() == null || venue.name().isBlank() || venue.address() == null || venue.address().isBlank()) {
            throw new IllegalArgumentException("venue cannot be null and must have name and address");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status cannot be null or blank");
        }
    }
}
