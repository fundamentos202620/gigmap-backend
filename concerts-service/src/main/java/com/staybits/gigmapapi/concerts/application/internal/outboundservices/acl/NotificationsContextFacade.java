package com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl;

import java.time.LocalDateTime;

/**
 * Port used to request notifications from the notifications microservice.
 */
public interface NotificationsContextFacade {
    void sendConcertReminder(Long userId, Long concertId, String concertTitle, String venueName, LocalDateTime dateTime);
}
