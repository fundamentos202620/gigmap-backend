package com.staybits.gigmapapi.notifications.application.internal.services;

import com.staybits.gigmapapi.notifications.application.internal.outboundservices.CloudMessagingService;
import com.staybits.gigmapapi.notifications.domain.model.aggregates.DeviceToken;
import com.staybits.gigmapapi.notifications.domain.model.aggregates.UserNotification;
import com.staybits.gigmapapi.notifications.domain.model.commands.CreateDeviceTokenCommand;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.DeviceTokenRepository;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.NotificationRepository;
import com.staybits.gigmapapi.notifications.infrastructure.persistence.jpa.repositories.UserNotificationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationDispatchServiceTest {

    @Mock
    NotificationRepository notificationRepository;
    @Mock
    UserNotificationRepository userNotificationRepository;
    @Mock
    DeviceTokenRepository deviceTokenRepository;
    @Mock
    CloudMessagingService cloudMessagingService;

    @InjectMocks
    NotificationDispatchService service;

    @Test
    void doesNotNotifyTheAuthorOfANewPost() {
        when(deviceTokenRepository.findAll()).thenReturn(List.of(token(1L, "author"), token(2L, "fan")));

        service.notifyAllUsersOfNewPost(5L, "Hola", "Rock Fans", "ana", 1L);

        verify(cloudMessagingService).sendNotification("fan", "ana en Rock Fans", "Hola");
        verifyNoMoreInteractions(cloudMessagingService);
        verify(userNotificationRepository, times(1)).save(any(UserNotification.class));
    }

    @Test
    void shortensLongPosts() {
        when(deviceTokenRepository.findAll()).thenReturn(List.of(token(2L, "fan")));

        service.notifyAllUsersOfNewPost(5L, "a".repeat(150), "Rock Fans", "ana", 1L);

        verify(cloudMessagingService).sendNotification("fan", "ana en Rock Fans", "a".repeat(100) + "...");
    }

    @Test
    void sendsTheReminderOfAConcert() {
        when(deviceTokenRepository.findAllByUserId(2L)).thenReturn(List.of(token(2L, "fan")));

        service.sendConcertReminder(2L, 7L, "Rock Night", "San Marcos", LocalDateTime.of(2027, 1, 15, 20, 0));

        verify(cloudMessagingService).sendNotification("fan", "Recordatorio de Concierto: Rock Night",
                "¡No te pierdas el concierto en San Marcos hoy a las 20:00!");
    }

    @Test
    void doesNotRepeatAReminder() {
        when(userNotificationRepository.existsByUserIdAndNotification_ConcertIdAndNotification_TitleStartingWith(
                2L, 7L, "Recordatorio de Concierto: ")).thenReturn(true);

        service.sendConcertReminder(2L, 7L, "Rock Night", "San Marcos", LocalDateTime.of(2027, 1, 15, 20, 0));

        verifyNoInteractions(cloudMessagingService, notificationRepository);
    }

    @Test
    void notifiesTheAuthorOfALike() {
        when(deviceTokenRepository.findAllByUserId(1L)).thenReturn(List.of(token(1L, "author")));

        service.notifyUserOfPostLike(1L, "luis", 5L);

        verify(cloudMessagingService).sendNotification("author", "Nueva interacción", "luis le dio like a tu publicación");
    }

    private DeviceToken token(Long userId, String token) {
        return new DeviceToken(new CreateDeviceTokenCommand(userId, token));
    }
}
