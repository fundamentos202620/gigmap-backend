package com.staybits.gigmapapi.notifications.infrastructure.cloudmessaging.firebase.services;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.staybits.gigmapapi.notifications.infrastructure.cloudmessaging.firebase.FirebaseCloudMessagingService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CloudMessagingServiceImpl implements FirebaseCloudMessagingService {

    private static final Logger logger = LoggerFactory.getLogger(CloudMessagingServiceImpl.class);

    @Override
    public void sendNotification(String token, String title, String body) {
        if (FirebaseApp.getApps().isEmpty()) {
            logger.warn("Firebase is not initialized. Skipping notification to token {}", token);
            return;
        }

        try {
            com.google.firebase.messaging.Notification notification = com.google.firebase.messaging.Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();

            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(notification)
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            logger.info("Notification sent successfully: {}", response);
        } catch (Exception e) {
            logger.error("Error sending notification: {}", e.getMessage());
        }
    }
}
