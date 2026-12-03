package com.staybits.gigmapapi.notifications.application.internal.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.staybits.gigmapapi.notifications.application.internal.outboundservices.CloudMessagingService;
import com.staybits.gigmapapi.notifications.domain.model.aggregates.DeviceToken;
import com.staybits.gigmapapi.notifications.domain.model.aggregates.Notification;
import com.staybits.gigmapapi.notifications.domain.model.aggregates.UserNotification;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.DeviceTokenRepository;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.NotificationRepository;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.UserNotificationRepository;

/**
 * Application service that orchestrates notification persistence and push delivery.
 * It is invoked by the internal REST controller exposed for other services.
 */
@Service
public class NotificationDispatchService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDispatchService.class);

    private final NotificationRepository notificationRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final CloudMessagingService cloudMessagingService;

    public NotificationDispatchService(
        NotificationRepository notificationRepository,
        UserNotificationRepository userNotificationRepository,
        DeviceTokenRepository deviceTokenRepository,
        CloudMessagingService cloudMessagingService
    ) {
        this.notificationRepository = notificationRepository;
        this.userNotificationRepository = userNotificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.cloudMessagingService = cloudMessagingService;
    }

    public void notifyAllUsersOfNewPost(Long postId, String postContent, String communityName, String username, Long userId) {
        String title = username + " en " + communityName;
        String body = postContent.length() > 100 ? postContent.substring(0, 100) + "..." : postContent;

        Notification newNotification = saveNotification(new Notification(title, body));

        List<DeviceToken> tokens = deviceTokenRepository.findAll();

        for (DeviceToken token : tokens) {
            if (token.getUserId().equals(userId)) {
                continue;
            }

            saveUserNotification(new UserNotification(token.getUserId(), newNotification));
            cloudMessagingService.sendNotification(token.getToken(), title, body);
        }
    }

    public void sendConcertReminder(Long userId, Long concertId, String concertTitle, String venueName, LocalDateTime dateTime) {
        String titlePrefix = "Recordatorio de Concierto: ";

        if (userNotificationRepository.existsByUserIdAndNotification_ConcertIdAndNotification_TitleStartingWith(userId, concertId, titlePrefix)) {
            return;
        }

        String formattedTime = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"));
        String title = titlePrefix + concertTitle;
        String body = "¡No te pierdas el concierto en " + venueName + " hoy a las " + formattedTime + "!";

        Notification newNotification = saveNotification(new Notification(title, body, concertId));

        List<DeviceToken> tokens = deviceTokenRepository.findAllByUserId(userId);

        for (DeviceToken token : tokens) {
            saveUserNotification(new UserNotification(userId, newNotification));
            cloudMessagingService.sendNotification(token.getToken(), title, body);
        }
    }

    public void notifyUserOfPostLike(Long authorId, String likerUsername, Long postId) {
        logger.info("Notifying user {} of like on post {} by {}", authorId, postId, likerUsername);
        String title = "Nueva interacción";
        String body = likerUsername + " le dio like a tu publicación";

        Notification newNotification = saveNotification(new Notification(title, body));

        List<DeviceToken> tokens = deviceTokenRepository.findAllByUserId(authorId);
        logger.info("Found {} device tokens for user {}", tokens.size(), authorId);

        for (DeviceToken token : tokens) {
            saveUserNotification(new UserNotification(authorId, newNotification));
            cloudMessagingService.sendNotification(token.getToken(), title, body);
            logger.info("Sent FCM notification to token {}", token.getToken());
        }
    }

    private Notification saveNotification(Notification notification) {
        try {
            return this.notificationRepository.save(notification);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Notification", e);
        }
    }

    private void saveUserNotification(UserNotification userNotification) {
        try {
            this.userNotificationRepository.save(userNotification);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create UserNotification", e);
        }
    }
}
