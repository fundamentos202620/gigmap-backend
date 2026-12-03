package com.staybits.gigmapapi.notifications.interfaces.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record ConcertReminderRequest(
        @Schema(example = "1") Long userId,
        @Schema(example = "1") Long concertId,
        @Schema(example = "Rock Night") String concertTitle,
        @Schema(example = "Estadio San Marcos") String venueName,
        @Schema(example = "2027-01-15T20:00:00") LocalDateTime dateTime) {
}
