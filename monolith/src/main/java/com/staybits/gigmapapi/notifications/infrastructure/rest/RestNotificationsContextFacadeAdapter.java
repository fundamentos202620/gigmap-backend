package com.staybits.gigmapapi.notifications.infrastructure.rest;

import com.staybits.gigmapapi.notifications.interfaces.acl.NotificationsContextFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * Anti-corruption adapter that fulfils the notifications facade by calling the
 * notifications microservice over REST.
 */
@Component
public class RestNotificationsContextFacadeAdapter implements NotificationsContextFacade {

    private final RestClient restClient;

    public RestNotificationsContextFacadeAdapter(
            @Value("${NOTIFICATIONS_SERVICE_URL:http://localhost:8083}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public void notifyAllUsersOfNewPost(Long postId, String postContent, String communityName, String username, Long userId) {
        post("/api/v1/internal/notifications/new-post",
                new NewPostPayload(postId, postContent, communityName, username, userId));
    }

    @Override
    public void sendConcertReminder(Long userId, Long concertId, String concertTitle, String venueName, LocalDateTime dateTime) {
        post("/api/v1/internal/notifications/concert-reminder",
                new ConcertReminderPayload(userId, concertId, concertTitle, venueName, dateTime));
    }

    @Override
    public void notifyUserOfPostLike(Long authorId, String likerUsername, Long postId) {
        post("/api/v1/internal/notifications/post-like",
                new PostLikePayload(authorId, likerUsername, postId));
    }

    private void post(String path, Object payload) {
        try {
            var request = restClient.post()
                    .uri(path)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload);

            String authorization = currentAuthorization();
            if (authorization != null) {
                request.header(HttpHeaders.AUTHORIZATION, authorization);
            }

            request.retrieve().toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw new IllegalStateException(
                    "Notifications service rejected request to " + path + ": " + e.getStatusCode(), e);
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "Notifications service is unreachable at " + path, e);
        }
    }

    private static String currentAuthorization() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
        }
        return null;
    }

    private record NewPostPayload(Long postId, String postContent, String communityName, String username, Long userId) {
    }

    private record ConcertReminderPayload(Long userId, Long concertId, String concertTitle, String venueName,
            LocalDateTime dateTime) {
    }

    private record PostLikePayload(Long authorId, String likerUsername, Long postId) {
    }
}
