package com.staybits.gigmapapi.notifications.interfaces.resources;

import io.swagger.v3.oas.annotations.media.Schema;

public record DeviceTokenResource(
        @Schema(example = "1") Long userId,
        @Schema(example = "fcm-device-token") String token) {
    
}
