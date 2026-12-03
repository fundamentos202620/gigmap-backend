package com.staybits.gigmapapi.relatedevents.interfaces.rest.resources;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

public record VenueResource(
        @Schema(example = "Estadio San Marcos") String name,
        @Schema(example = "Av. Venezuela, Lima") String address,
        @Schema(example = "-12.0564") BigDecimal latitude,
        @Schema(example = "-77.0844") BigDecimal longitude,
        @Schema(example = "32000") Integer capacity
) {
    public VenueResource {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Venue name cannot be null or blank");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Venue address cannot be null or blank");
        }
        if (name.length() > 200 || address.length() > 500) {
            throw new IllegalArgumentException("Venue name cannot exceed 200 characters nor address 500");
        }
        if (latitude == null || latitude.compareTo(new BigDecimal("-90")) < 0 || latitude.compareTo(new BigDecimal("90")) > 0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude == null || longitude.compareTo(new BigDecimal("-180")) < 0 || longitude.compareTo(new BigDecimal("180")) > 0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        if (capacity == null || capacity < 5000 || capacity > 80000) {
            throw new IllegalArgumentException("Capacity must be between 5000 and 80000");
        }
    }
}
