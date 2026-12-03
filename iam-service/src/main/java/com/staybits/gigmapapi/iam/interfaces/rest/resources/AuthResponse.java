package com.staybits.gigmapapi.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "user@example.com") String email,
        @Schema(example = "john_doe") String username,
        @Schema(example = "John Doe") String name,
        @Schema(example = "ARTIST") String role,
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9.payload.signature") String token,
        @Schema(example = "Login successful") String message) {}
