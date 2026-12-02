package com.staybits.gigmapapi.notifications.interfaces.internal;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import com.staybits.gigmapapi.notifications.application.internal.services.NotificationDispatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Internal endpoints used by other services to trigger notifications.
 * They are not part of the public API exposed through the gateway.
 */
@RestController
@RequestMapping(value = "/api/v1/internal/notifications", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Internal Notifications", description = "Service-to-service notification triggers")
public class InternalNotificationsController {

    private final NotificationDispatchService notificationDispatchService;

    public InternalNotificationsController(NotificationDispatchService notificationDispatchService) {
        this.notificationDispatchService = notificationDispatchService;
    }

    @PostMapping("/new-post")
    @Operation(summary = "Notify all users of a new post", description = "Store and push the notice of a new post to every device except those of its author")
    @ApiResponse(responseCode = "202", description = "Notification accepted")
    public ResponseEntity<Void> notifyAllUsersOfNewPost(@RequestBody NewPostNotificationRequest request) {
        notificationDispatchService.notifyAllUsersOfNewPost(
                request.postId(),
                request.postContent(),
                request.communityName(),
                request.username(),
                request.userId());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/concert-reminder")
    @Operation(summary = "Send a concert reminder to a user", description = "Store and push the reminder of a concert, once per user and concert")
    @ApiResponse(responseCode = "202", description = "Notification accepted")
    public ResponseEntity<Void> sendConcertReminder(@RequestBody ConcertReminderRequest request) {
        notificationDispatchService.sendConcertReminder(
                request.userId(),
                request.concertId(),
                request.concertTitle(),
                request.venueName(),
                request.dateTime());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/post-like")
    @Operation(summary = "Notify a user that their post was liked", description = "Store and push the notice of a like to the author of the post")
    @ApiResponse(responseCode = "202", description = "Notification accepted")
    public ResponseEntity<Void> notifyUserOfPostLike(@RequestBody PostLikeNotificationRequest request) {
        notificationDispatchService.notifyUserOfPostLike(
                request.authorId(),
                request.likerUsername(),
                request.postId());
        return ResponseEntity.accepted().build();
    }
}
