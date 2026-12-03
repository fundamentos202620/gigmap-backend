package com.staybits.gigmapapi.concerts.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlatformResource(
        @Schema(example = "Teleticket") String platformName,
        @Schema(example = "https://example.com/teleticket.png") String platformImage
) {
}
