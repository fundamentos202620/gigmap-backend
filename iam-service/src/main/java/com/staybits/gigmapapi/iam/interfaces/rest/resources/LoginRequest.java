package com.staybits.gigmapapi.iam.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
    @Schema(description = "Email or username", example = "user@example.com")
    @NotBlank(message = "Email or username is required")
    String emailOrUsername,
    
    @Schema(description = "Password", example = "password123")
    @NotBlank(message = "Password is required")
    String password
) {}
