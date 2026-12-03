package com.staybits.gigmapapi.concerts.infrastructure.rest;

import com.staybits.gigmapapi.concerts.application.internal.outboundservices.acl.NotificationsContextFacade;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceRestClientFactory;
import com.staybits.gigmapapi.shared.infrastructure.rest.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;

/**
 * Anti-corruption adapter that requests notifications over REST.
 */
@Component
public class RestNotificationsContextFacadeAdapter implements NotificationsContextFacade {

    private final RestClient restClient;

    public RestNotificationsContextFacadeAdapter(
            @Value("${NOTIFICATIONS_SERVICE_URL:http://localhost:8083}") String baseUrl) {
        this.restClient = ServiceRestClientFactory.create(baseUrl);
    }

    @Override
    public void sendConcertReminder(Long userId, Long concertId, String concertTitle, String venueName,
                                    LocalDateTime dateTime) {
        try {
            restClient.post()
                    .uri("/api/v1/internal/notifications/concert-reminder")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ConcertReminderPayload(userId, concertId, concertTitle, venueName, dateTime))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Notifications service is unavailable", e);
        }
    }

    private record ConcertReminderPayload(Long userId, Long concertId, String concertTitle, String venueName,
                                          LocalDateTime dateTime) {
    }
}
