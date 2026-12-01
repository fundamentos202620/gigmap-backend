package com.staybits.gigmapapi.notifications.interfaces.internal;

import java.time.LocalDateTime;

public record ConcertReminderRequest(
        Long userId,
        Long concertId,
        String concertTitle,
        String venueName,
        LocalDateTime dateTime) {
}
