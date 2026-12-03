package com.staybits.gigmapapi.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateUserResource(
        @Schema(example = "user@example.com") String email,
        @Schema(example = "john_doe") String username,
        @Schema(example = "John Doe") String name,
        @Schema(example = "ARTIST") String role,
        @Schema(example = "https://example.com/photo.png") String imagenUrl,
        @Schema(example = "Rock band from Lima") String descripcion,
        @Schema(example = "https://example.com/banner.png") String bannerUrl,
        @Schema(example = "ROCK") String generoMusical,
        @Schema(example = "https://example.com") String sitioWeb,
        @Schema(example = "https://open.spotify.com/artist/1") String spotifyUrl,
        @Schema(example = "https://instagram.com/john_doe") String instagramUrl,
        @Schema(example = "https://youtube.com/@john_doe") String youtubeUrl) {
}
